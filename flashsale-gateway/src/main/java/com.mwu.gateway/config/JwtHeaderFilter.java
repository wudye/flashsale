package com.mwu.gateway.config;


import com.mwu.core.util.enums.CommonConstants;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class JwtHeaderFilter implements WebFilter {

    private static final String USER_ID_HEADER = CommonConstants.USER_ID_HEADER;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return exchange.getPrincipal()
                .cast(Authentication.class)
                .flatMap(auth -> {
                    String userId = extractUserId(auth);
                    if (userId != null && !userId.isBlank()) {
                        ServerHttpRequest mutated = exchange.getRequest().mutate()
                                .header(USER_ID_HEADER, userId)
                                .build();
                        return chain.filter(exchange.mutate().request(mutated).build());
                    }
                    return chain.filter(exchange);
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    private String extractUserId(Authentication auth) {
        if (auth instanceof JwtAuthenticationToken) {
            JwtAuthenticationToken jwtAuth = (JwtAuthenticationToken) auth;
            // 优先取自定义 claim "userId"，再回退到 "sub"
            Object u = jwtAuth.getToken().getClaims().get("userId");
            if (u != null) return String.valueOf(u);
            Object sub = jwtAuth.getToken().getClaims().get("sub");
            if (sub != null) return String.valueOf(sub);
        }
        // 其它类型 Authentication：使用 name()
        if (auth != null) {
            return auth.getName();
        }
        return null;
    }
}
