package org.example.apigateway.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtFilter implements GatewayFilter {
    private final String loginUrl;
    private final String validateUrl;

    private final SecurityUtil securityUtil;


    public JwtFilter(SecurityUtil securityUtil,
                     @Value("${VALIDATE_PATH}") String validateUrl,
                     @Value("${LOGIN_PATH}") String loginUrl) {
        this.securityUtil = securityUtil;

        this.validateUrl = validateUrl;
        this.loginUrl = loginUrl;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (!requireAuthentication(request)) {
            return chain.filter(exchange);
        }

        if (!isTokenValid(request)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }

    private boolean requireAuthentication(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        
        return !(path.equals(loginUrl) || path.equals(validateUrl));
    }

    private boolean isTokenValid(ServerHttpRequest request) {
        String token = securityUtil.getTokenFromHeader(request);

        return token != null && securityUtil.validateToken(token);
    }
}
