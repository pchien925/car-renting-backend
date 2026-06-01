package com.base.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.security.interfaces.RSAPublicKey;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class ResourceServerConfig {
    @Value("${rsa.public-key}")
    private RSAPublicKey publicKey;

    private final JsonToUrlEncodedAuthenticationFilter jsonFilter;

    @Bean
    @Order(2)
    SecurityFilterChain resourceServerSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterAfter(jsonFilter, BasicAuthenticationFilter.class)
                .authorizeHttpRequests(authorize -> authorize
                                .requestMatchers("/public/**", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/health", "/api/token", "/api/auth/logout").permitAll()
                                .requestMatchers(
                                        "/api/v1/auth/login",
                                        "/api/v1/auth/register/**",
                                        "/api/v1/auth/forget-password",
                                        "/api/v1/auth/reset-password",
                                        "/api/v1/car/public-list",
                                        "/api/v1/car/get/**",
                                        "/api/v1/car/*/unavailable-dates",
                                        "/api/v1/car-feature/public-list",
                                        "/api/v1/car-brand/public-list",
                                        "/api/v1/car-model/public-list",
                                        "/api/v1/promotion/public-list",
                                        "/api/v1/booking/calculate-price",
                                        "/api/v1/setting/public-list",
                                        "/api/v1/review/public-list",
                                        "/api/v1/user/public-get/**"
                                ).permitAll()
                                .requestMatchers("/api/v1/file/download/**").permitAll()
                                .requestMatchers("/api/v1/payment/vnpay-ipn").permitAll()
                                .requestMatchers("/api/v1/payment/vnpay-return").permitAll()
                                .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.decoder(jwtDecoder()).jwtAuthenticationConverter(new CustomJwtAuthenticationConverter()))
                );
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }
}
