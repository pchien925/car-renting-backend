package com.base.config;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter defaultAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(@Nonnull Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
//        log.info("Authorities: {}", authorities);
        Collection<GrantedAuthority> combinedAuthorities = Stream.concat(
                defaultAuthoritiesConverter.convert(jwt).stream(),
                authorities.stream()
        ).collect(Collectors.toSet());

        String principalName = jwt.getClaimAsString("user_name");
        if (principalName == null || principalName.isBlank()) {
            principalName = jwt.getClaimAsString("email");
        }
        if (principalName == null || principalName.isBlank()) {
            principalName = jwt.getSubject();
        }
        if (principalName == null || principalName.isBlank()) {
            principalName = "anonymousUser";
        }

        return new JwtAuthenticationToken(jwt, combinedAuthorities, principalName);
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        List<String> authoritiesClaim = jwt.getClaimAsStringList("authorities");
        if (authoritiesClaim != null) {
            return authoritiesClaim.stream()
                    .map(auth -> new SimpleGrantedAuthority("ROLE_" + auth))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
