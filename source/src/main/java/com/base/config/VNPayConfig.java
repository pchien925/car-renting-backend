package com.base.config;

import com.base.constant.BaseConstant;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.model.Setting;
import com.base.repository.SettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class VNPayConfig {

    private final SettingRepository settingRepository;

    private String getConfig(String key) {
        return settingRepository.findFirstByGroupNameAndKeyName(BaseConstant.SETTING_GROUP_NAME_VNPAY, key)
                .map(Setting::getValueData)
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