package com.base.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class CustomGrantAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {
    private final AuthorizationGrantType grantType;
    private final Map<String, String> parameters;

    public CustomGrantAuthenticationToken(String grantTypeValue, Authentication clientPrincipal, Map<String, Object> additionalParameters) {
        super(new AuthorizationGrantType(grantTypeValue), clientPrincipal, additionalParameters);
        this.grantType = new AuthorizationGrantType(grantTypeValue);
        this.parameters = convertToStringMap(additionalParameters);
    }

    @Override
    public AuthorizationGrantType getGrantType() {
        return this.grantType;
    }

    public String getParameter(String key) {
        return parameters.get(key);
    }

    private Map<String, String> convertToStringMap(Map<String, Object> input) {
        if (input == null || input.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>();
        input.forEach((key, value) -> {
            if (value instanceof String) {
                result.put(key, (String) value);
            } else {
                throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);
            }
        });
        return result;
    }
}
