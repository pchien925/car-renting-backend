package com.base.config;

import com.base.dto.account.AccountForTokenDto;
import com.base.model.TablePrefix;
import com.base.util.ZipUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;

import java.time.Instant;
import java.util.*;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class CustomOAuth2TokenCustomizer implements org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer<JwtEncodingContext> {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void customize(JwtEncodingContext context) {
        if (context.getTokenType().equals(OAuth2TokenType.ACCESS_TOKEN)) {
            Authentication principal = context.getPrincipal();
            String username = principal.getName();
            Map<String, Object> additionalInfo;
            String grantType = context.getAuthorizationGrantType().getValue();
            if (Objects.equals(grantType, SecurityConstant.GRANT_TYPE_PASSWORD)){
                additionalInfo = getAdditionalInfoTypePass(username, grantType);
            } else if (Objects.equals(grantType, SecurityConstant.GRANT_TYPE_EMAIL)){
                additionalInfo = getAdditionalInfoTypeEmail(username, grantType);
            } else {
                return;
            }
            Instant expiresAt = Instant.now().plus(context.getRegisteredClient().getTokenSettings().getAccessTokenTimeToLive());

            List<String> authorities = principal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .expiresAt(expiresAt)
                    .id(UUID.randomUUID().toString())
                    .claim("scope", context.getRegisteredClient().getScopes())
                    .claim("authorities", authorities)
                    .claim("client_id", context.getRegisteredClient().getClientId())
                    .claims(c -> c.putAll(additionalInfo))
                    .build();
            context.getClaims().claims(existingClaims -> {
                existingClaims.clear();
                existingClaims.putAll(claims.getClaims());
            });
//            context.getJwsHeader()
//                    .algorithm(SignatureAlgorithm.RS256)
//                    .type("JWT");
        }
    }

    private Map<String, Object> getAdditionalInfoTypePass(String username, String grantType) {
        Map<String, Object> additionalInfo = new HashMap<>();
        AccountForTokenDto accountForTokenDto = getAccountByUsername(username);

        if (accountForTokenDto != null) {
            Long accountId = accountForTokenDto.getId();
            String kind = accountForTokenDto.getKind() + "";
            String permission = "<>";
            Integer userKind = accountForTokenDto.getKind(); // kind user là admin hay là gì
            Boolean isSuperAdmin = accountForTokenDto.getIsSuperAdmin();
            additionalInfo.put("user_id", accountId);
            additionalInfo.put("user_profile_id", accountForTokenDto.getUserId());
            additionalInfo.put("user_name", username);
            additionalInfo.put("user_kind", kind);
            additionalInfo.put("grant_type", grantType == null ? SecurityConstant.GRANT_TYPE_PASSWORD : grantType);
            String DELIM = "|";

            String additionalInfoStr = ZipUtils.zipString(accountId + DELIM
                    + kind + DELIM
                    + permission + DELIM
                    + userKind + DELIM
                    + username + DELIM
                    + isSuperAdmin);
            additionalInfo.put("additional_info", additionalInfoStr);
        }

        return additionalInfo;
    }

    private Map<String, Object> getAdditionalInfoTypeEmail(String email, String grantType) {
        Map<String, Object> additionalInfo = new HashMap<>();
        AccountForTokenDto accountForTokenDto = getAccountByEmail(email);

        if (accountForTokenDto != null) {
            Long accountId = accountForTokenDto.getId();
            String kind = accountForTokenDto.getKind() + "";
            String permission = "<>";
            Integer userKind = accountForTokenDto.getKind(); // kind user là admin hay là gì
            Boolean isSuperAdmin = accountForTokenDto.getIsSuperAdmin();
            String username = accountForTokenDto.getUsername();
            additionalInfo.put("user_id", accountId);
            additionalInfo.put("user_profile_id", accountForTokenDto.getUserId());
            additionalInfo.put("user_name", email);
            additionalInfo.put("email", email);
            additionalInfo.put("user_kind", kind);
            additionalInfo.put("grant_type", grantType == null ? SecurityConstant.GRANT_TYPE_PASSWORD : grantType);
            String DELIM = "|";

            String additionalInfoStr = ZipUtils.zipString(accountId + DELIM
                    + kind + DELIM
                    + permission + DELIM
                    + userKind + DELIM
                    + (username != null ? username : email) + DELIM
                    + isSuperAdmin);
            additionalInfo.put("additional_info", additionalInfoStr);
        }

        return additionalInfo;
    }

    private AccountForTokenDto getAccountByUsername(String username) {
        try {
            String query = "SELECT " +
                    "acc.id, " +
                    "u.kind, " +
                    "acc.username, " +
                    "acc.email, " +
                    "u.full_name AS fullName, " +
                    "acc.is_super_admin AS isSuperAdmin, " +
                    "u.id AS userId " +
                    "FROM " + TablePrefix.PREFIX_TABLE + "account acc " +
                    "INNER JOIN " + TablePrefix.PREFIX_TABLE + "user u ON acc.id = u.account_id " +
                    "WHERE acc.username = ? AND acc.status = 1 " +
                    "LIMIT 1";
            log.debug(query);
            List<AccountForTokenDto> dto = jdbcTemplate.query(query, new BeanPropertyRowMapper<>(AccountForTokenDto.class), username);
            if (dto.size() > 0) return dto.get(0);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private AccountForTokenDto getAccountByEmail(String email) {
        try {
            String query = "SELECT " +
                    "acc.id, " +
                    "u.kind, " +
                    "acc.username, " +
                    "acc.email, " +
                    "u.full_name AS fullName, " +
                    "acc.is_super_admin AS isSuperAdmin, " +
                    "u.id AS userId " +
                    "FROM " + TablePrefix.PREFIX_TABLE + "account acc " +
                    "INNER JOIN " + TablePrefix.PREFIX_TABLE + "user u ON acc.id = u.account_id " +
                    "WHERE acc.email = ? AND acc.status = 1 " +
                    "LIMIT 1";
            log.debug(query);
            List<AccountForTokenDto> dto = jdbcTemplate.query(query, new BeanPropertyRowMapper<>(AccountForTokenDto.class), email);
            if (!dto.isEmpty()) return dto.get(0);
            return null;
        } catch (Exception e) {
            log.error("Error getAccountByEmail: {}", e.getMessage());
            return null;
        }
    }

    private List<String> getPermissionsByUsername(String username) {
        try {
            String query = "SELECT p.p_code " +
                    "FROM " + TablePrefix.PREFIX_TABLE + "permission p " +
                    "JOIN " + TablePrefix.PREFIX_TABLE + "permission_group pg ON p.id = pg.permission_id " +
                    "JOIN " + TablePrefix.PREFIX_TABLE + "account a ON a.group_id = pg.group_id " +
                    "WHERE a.username = ? AND a.status = 1";
            log.debug(query);
            return jdbcTemplate.queryForList(query, String.class, username);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
