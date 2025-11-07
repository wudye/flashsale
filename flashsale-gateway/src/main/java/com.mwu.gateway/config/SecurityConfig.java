package com.mwu.gateway.config;


import com.mwu.gateway.properties.IgnoreProperties;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;


@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Resource
    private IgnoreProperties ignoreProperties;

    @Resource
    private JwtHeaderFilter jwtHeaderFilter;

    // 一些常见的公开路径（可按需调整或直接把更多路径放进 IgnoreProperties）
    private static final String[] COMMON_PUBLIC = new String[]{
            "/favicon.ico",
            "/actuator/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/webjars/**",
            "/oauth2/authorization/**",
            "/login/oauth2/code/**"
    };

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        String[] white = ignoreProperties != null && ignoreProperties.getWhiteUrl() != null
                ? ignoreProperties.getWhiteUrl().toArray(new String[0])
                : new String[0];

        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(cors -> {}) // 使用默认 CORS 配置或按需自定义
                .authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers(COMMON_PUBLIC).permitAll()
                        .pathMatchers(white).permitAll()
                        .anyExchange().authenticated()
                )
                // 启用 OAuth2 resource server 的 JWT 支持（会使用项目中声明的 ReactiveJwtDecoder Bean，如果有的话）
                //.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}))
                // 在认证后写入 USER_ID_HEADER 到请求头，位置选在 AUTHENTICATION 之后
                .addFilterAfter(jwtHeaderFilter, SecurityWebFiltersOrder.AUTHENTICATION);

        return http.build();
    }


    @Value("${jwt.secret}")
    private String jwtSecret;

    // check the request jwttoken valid and expire or not
    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

        NimbusReactiveJwtDecoder jwtDecoder = NimbusReactiveJwtDecoder.withSecretKey(secretKey).build();

        // 严格时间校验（无宽限）以匹配 account 模块的行为
        OAuth2TokenValidator<Jwt> timestampValidator = new JwtTimestampValidator(Duration.ofSeconds(0));
        jwtDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(timestampValidator));

        return jwtDecoder;
    }
}
