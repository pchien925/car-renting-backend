package com.base.config;

import com.base.service.impl.UserDetailServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RequiredArgsConstructor
public class CustomGrantAuthenticationProvider implements AuthenticationProvider {
    private final OAuth2AuthorizationService authorizationService;
    private final OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator;
    private final UserDetailServiceImpl userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        CustomGrantAuthenticationToken customGrantAuthentication = (CustomGrantAuthenticationToken) authentication;

        OAuth2ClientAuthenticationToken clientPrincipal = getAuthenticatedClientElseThrowInvalidClient(authentication);
        RegisteredClient registeredClient = clientPrincipal.getRegisteredClient();

        if (registeredClient == null || !registeredClient.getAuthorizationGrantTypes().contains(customGrantAuthentication.getGrantType())) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.UNAUTHORIZED_CLIENT);
        }

        Authentication userPrincipal = authenticateUser(customGrantAuthentication);

        //generate access token
        OAuth2Token generatedAccessToken = generateToken(userPrincipal, registeredClient, customGrantAuthentication, OAuth2TokenType.ACCESS_TOKEN);
        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                generatedAccessToken.getTokenValue(),
                generatedAccessToken.getIssuedAt(),
                generatedAccessToken.getExpiresAt()
        );

        OAuth2Token generatedRefreshToken = generateToken(userPrincipal, registeredClient, customGrantAuthentication, OAuth2TokenType.REFRESH_TOKEN);
        OAuth2RefreshToken refreshToken = new OAuth2RefreshToken(
                generatedRefreshToken.getTokenValue(),
                generatedRefreshToken.getIssuedAt(),
                generatedRefreshToken.getExpiresAt()
        );

        Map<String, Object> claims = (generatedAccessToken instanceof ClaimAccessor)
                ? ((ClaimAccessor) generatedAccessToken).getClaims()
                : new HashMap<>();

        OAuth2Authorization authorization = OAuth2Authorization.withRegisteredClient(registeredClient)
                .principalName(userPrincipal.getName())
                .authorizationGrantType(customGrantAuthentication.getGrantType())
                .authorizedScopes(registeredClient.getScopes())
                .accessToken(accessToken)
                .refreshToken(refreshToken).build();

        this.authorizationService.save(authorization);

        Map<String, Object> additionalParameters = new HashMap<>(claims);
        additionalParameters.remove("authorities");

        return new OAuth2AccessTokenAuthenticationToken(registeredClient, clientPrincipal, accessToken, refreshToken, additionalParameters);
    }

    private Authentication authenticateUser(CustomGrantAuthenticationToken customGrantAuthentication) {
        String grantTypeValue = customGrantAuthentication.getGrantType().getValue();
        if (Objects.equals(grantTypeValue, SecurityConstant.GRANT_TYPE_PASSWORD)) {
            return authenticateByUsername(customGrantAuthentication);
        } else if (Objects.equals(grantTypeValue, SecurityConstant.GRANT_TYPE_EMAIL)) {
            return authenticateByEmail(customGrantAuthentication);
        } else {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.UNSUPPORTED_GRANT_TYPE);
        }
    }

    private Authentication authenticateByUsername(CustomGrantAuthenticationToken customGrantAuthentication) {
        String username = customGrantAuthentication.getParameter("username");
        String password = customGrantAuthentication.getParameter("password");
        if (username == null || password == null) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);
        }
        try {
            UserDetails user = userService.loadUserByUsername(username);

            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new BadCredentialsException("Invalid username or password!");
            }
            if (!user.isEnabled()) {
                OAuth2Error error = new OAuth2Error("invalid_grant", "User account is disabled", null);
                throw new OAuth2AuthenticationException(error);
            }

            return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        } catch (UsernameNotFoundException | BadCredentialsException e) {
            OAuth2Error error = new OAuth2Error(
                    "invalid_grant",
                    "Invalid username or password!",
                    null
            );
            throw new OAuth2AuthenticationException(error);
        }
    }

    private Authentication authenticateByEmail(CustomGrantAuthenticationToken customGrantAuthentication) {
        String email = customGrantAuthentication.getParameter("email");
        String password = customGrantAuthentication.getParameter("password");
        if (email == null || password == null) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);
        }

        try {
            UserDetails user = userService.loadUserByEmail(email);

            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new BadCredentialsException("Invalid email or password!");
            }
            if (!user.isEnabled()) {
                OAuth2Error error = new OAuth2Error("invalid_grant", "User account is disabled", null);
                throw new OAuth2AuthenticationException(error);
            }

            return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        } catch (UsernameNotFoundException | BadCredentialsException e) {
            OAuth2Error error = new OAuth2Error(
                    "invalid_grant",
                    "Invalid phone or password!",
                    null
            );
            throw new OAuth2AuthenticationException(error);
        }
    }

    private OAuth2Token generateToken(Authentication principal, RegisteredClient registeredClient,
                                      CustomGrantAuthenticationToken grant, OAuth2TokenType tokenType) {
        OAuth2TokenContext context = DefaultOAuth2TokenContext.builder()
                .registeredClient(registeredClient)
                .principal(principal)
                .authorizationServerContext(AuthorizationServerContextHolder.getContext())
                .tokenType(tokenType)
                .authorizationGrantType(grant.getGrantType())
                .authorizationGrant(grant)
                .build();
        OAuth2Token token = tokenGenerator.generate(context);
        if (token == null) {
            throw new OAuth2AuthenticationException(new OAuth2Error(
                    OAuth2ErrorCodes.SERVER_ERROR, "Failed to generate " + tokenType.getValue() + " token.", null
            ));
        }
        return token;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return CustomGrantAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private static OAuth2ClientAuthenticationToken getAuthenticatedClientElseThrowInvalidClient(Authentication authentication) {
        OAuth2ClientAuthenticationToken clientPrincipal = null;
        if (OAuth2ClientAuthenticationToken.class.isAssignableFrom(authentication.getPrincipal().getClass())) {
            clientPrincipal = (OAuth2ClientAuthenticationToken) authentication.getPrincipal();
        }
        if (clientPrincipal != null && clientPrincipal.isAuthenticated()) {
            return clientPrincipal;
        }
        throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_CLIENT);
    }
}
