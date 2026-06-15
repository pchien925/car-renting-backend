package com.base.config;

import com.base.constant.BaseConstant;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.model.Setting;
import com.base.repository.SettingRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class VNPayConfig {

    private final SettingRepository settingRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private String getConfig(String key) {
        return settingRepository.findFirstByGroupNameAndKeyName(BaseConstant.SETTING_GROUP_NAME_VNPAY, key)
                .map(Setting::getValueData)
                .map(String::trim)
                .orElse("");
    }

    public String buildPaymentUrl(String txnRef, BigDecimal amount, String ip, String orderInfo) {
        String tmnCode = getConfig("tmn_code");
        String hashSecret = getConfig("hash_secret");
        String payUrl = getConfig("pay_url");
        String returnUrl = getConfig("return_url");
        String version = getConfig("version");
        if (version.isBlank()) version = "2.1.0";

        if (tmnCode.isBlank() || payUrl.isBlank() || returnUrl.isBlank()) {
            throw new BadRequestException("Missing VNPay configuration (tmn_code/pay_url/return_url)", ErrorCode.PAYMENT_ERROR_NOT_FOUND);
        }
        if (hashSecret.isBlank()) {
            throw new BadRequestException("VNPay Hash Secret is empty", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
        }

        long vnpAmount = amount.multiply(BigDecimal.valueOf(100)).longValue();

        ZoneId vnZone = ZoneId.of("Asia/Ho_Chi_Minh");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version",    version);
        params.put("vnp_Command",    "pay");
        params.put("vnp_TmnCode",    tmnCode);
        params.put("vnp_Amount",     String.valueOf(vnpAmount));
        params.put("vnp_CurrCode",   "VND");
        params.put("vnp_TxnRef",     txnRef);
        params.put("vnp_OrderInfo",  orderInfo);
        params.put("vnp_OrderType",  "other");
        params.put("vnp_Locale",     "vn");
        params.put("vnp_ReturnUrl",  returnUrl);
        params.put("vnp_IpAddr",     ip);
        params.put("vnp_CreateDate", LocalDateTime.now(vnZone).format(fmt));
        params.put("vnp_ExpireDate", LocalDateTime.now(vnZone).plusMinutes(15).format(fmt));

        String hashData = buildHashData(params);
        String secureHash = hmacSHA512(hashSecret, hashData);

        return payUrl + "?" + buildQueryString(params) + "&vnp_SecureHash=" + secureHash;
    }

    public boolean verifyIpn(Map<String, String> params) {
        String receivedHash = params.get("vnp_SecureHash");
        if (receivedHash == null) {
            throw new BadRequestException("Missing vnp_SecureHash in IPN params", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
        }

        String hashSecret = getConfig("hash_secret");
        if (hashSecret.isBlank()) {
            throw new BadRequestException("VNPay Hash Secret is empty", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
        }

        Map<String, String> signParams = new TreeMap<>(params);
        signParams.remove("vnp_SecureHash");
        signParams.remove("vnp_SecureHashType");

        String hashData = buildHashData(signParams);
        String expectedHash = hmacSHA512(hashSecret, hashData);

        if (!expectedHash.equalsIgnoreCase(receivedHash)) {
            throw new BadRequestException("Invalid VNPay signature", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
        }

        return true;
    }

    public boolean verifySignature(Map<String, String> params) {
        return verifyIpn(params);
    }

    private String buildHashData(Map<String, String> params) {
        return params.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isBlank())
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private String buildQueryString(Map<String, String> params) {
        return params.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .map(s -> s.replace("+", "%20"))
                .collect(Collectors.joining("&"));
    }

    /**
     * Build raw hash data for VNPay refund API (no URL encoding, just key=value joined by &).
     * The order of fields in the hash string MUST match VNPay specification exactly.
     */
    private String buildRawHashData(String... keyValuePairs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            if (i > 0) sb.append("&");
            sb.append(keyValuePairs[i])
                    .append("=")
                    .append(URLEncoder.encode(keyValuePairs[i + 1], StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    /**
     * Process VNPay refund request.
     *
     * VNPay refund API requires:
     * - Content-Type: application/json  (NOT form-urlencoded)
     * - Endpoint: separate from pay_url — configured as "refund_url" in settings
     *   Sandbox:    https://sandbox.vnpayment.vn/merchant_webapi/api/transaction
     *   Production: https://vnpayment.vn/merchant_webapi/api/transaction
     * - Response field to check: vnp_ResponseCode == "00"  (NOT RspCode)
     *
     * @param txnRef          Our transaction reference (vnp_TxnRef)
     * @param amount          Amount to refund
     * @param transactionNo   VNPay transaction number from original payment (vnp_TransactionNo)
     * @param transactionDate Payment transaction date from original (vnp_PayDate, format yyyyMMddHHmmss)
     * @param createdBy       Who created the refund request
     * @return true if refund request is accepted by VNPay (vnp_ResponseCode = "00")
     */
    public boolean processRefund(String txnRef, BigDecimal amount, String transactionNo, String transactionDate, String createdBy) {
        String tmnCode   = getConfig("tmn_code");
        String hashSecret = getConfig("hash_secret");

        String apiEndpoint = getConfig("refund_url");
        if (apiEndpoint.isBlank()) {
            String payUrl = getConfig("pay_url");
            apiEndpoint = payUrl.contains("sandbox")
                    ? "https://sandbox.vnpayment.vn/merchant_webapi/api/transaction"
                    : "https://vnpayment.vn/merchant_webapi/api/transaction";
        }

        if (tmnCode.isBlank() || hashSecret.isBlank()) {
            throw new BadRequestException("Missing VNPay configuration for refund", ErrorCode.PAYMENT_ERROR_NOT_FOUND);
        }

        ZoneId vnZone = ZoneId.of("Asia/Ho_Chi_Minh");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String requestId  = txnRef + "_" + System.currentTimeMillis();
        String createDate = LocalDateTime.now(vnZone).format(fmt);
        String vnpAmount  = String.valueOf(amount.multiply(BigDecimal.valueOf(100)).longValue());
        String ipAddr     = "127.0.0.1";
        String orderInfo  = "Hoan tien don hang " + txnRef;
        String transactionType = "02";

        // Định dạng: value1|value2|value3|...
        String hashData = String.join("|",
                requestId,          // vnp_RequestId
                "2.1.0",            // vnp_Version
                "refund",           // vnp_Command
                tmnCode,            // vnp_TmnCode
                transactionType,    // vnp_TransactionType
                txnRef,             // vnp_TxnRef
                vnpAmount,          // vnp_Amount
                transactionNo,      // vnp_TransactionNo
                transactionDate,    // vnp_TransactionDate
                createdBy,          // vnp_CreateBy
                createDate,         // vnp_CreateDate
                ipAddr,             // vnp_IpAddr
                orderInfo           // vnp_OrderInfo
        );

        String secureHash = hmacSHA512(hashSecret, hashData);

        Map<String, String> body = new LinkedHashMap<>();
        body.put("vnp_RequestId",       requestId);
        body.put("vnp_Version",         "2.1.0");
        body.put("vnp_Command",         "refund");
        body.put("vnp_TmnCode",         tmnCode);
        body.put("vnp_TransactionType", transactionType);
        body.put("vnp_TxnRef",          txnRef);
        body.put("vnp_Amount",          vnpAmount);
        body.put("vnp_TransactionNo",   transactionNo);
        body.put("vnp_TransactionDate", transactionDate);
        body.put("vnp_CreateBy",        createdBy);
        body.put("vnp_CreateDate",      createDate);
        body.put("vnp_IpAddr",          ipAddr);
        body.put("vnp_OrderInfo",       orderInfo);
        body.put("vnp_SecureHash",      secureHash);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            String jsonBody = objectMapper.writeValueAsString(body);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiEndpoint, entity, String.class);

            String responseBody = response.getBody();
            if (responseBody == null) return false;

            JsonNode json = objectMapper.readTree(responseBody);
            String responseCode = json.path("vnp_ResponseCode").asText("");

            if ("00".equals(responseCode)) {
                log.info("[VNPay Refund] Success for txnRef={}", txnRef);
                return true;
            }

            return false;

        } catch (Exception e) {
            log.error("[VNPay Refund] Error calling VNPay API for txnRef={}", txnRef, e);
            return false;
        }
    }

    private String hmacSHA512(String key, String data) {
        try {
            if (key == null || key.isBlank()) throw new BadRequestException("VNPay Hash Secret is empty", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("HMAC-SHA512 error", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
        }
    }
}