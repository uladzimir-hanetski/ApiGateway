package org.example.apigateway.config;

import org.example.apigateway.util.JwtFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    @Value("${USER_SERVICE_URL}")
    private String userServiceUrl;

    @Value("${AUTH_SERVICE_URL}")
    private String authServiceUrl;

    @Value("${ORDER_SERVICE_URL}")
    private String orderServiceUrl;

    private final JwtFilter jwtFilter;

    public GatewayConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r
                        .path("/v1/users/**", "/v1/cards/**")
                        .filters(f -> f
                                .filter(jwtFilter))
                        .uri(userServiceUrl))
                .route("auth-service", r -> r
                        .path("/v1/auth/**")
                        .and()
                        .not(p -> p.path("/v1/auth/register"))
                        .filters(f -> f
                                .filter(jwtFilter))
                        .uri(authServiceUrl))
                .route("order-service", r -> r
                        .path("/api/v1/orders/**", "/api/v1/order_items/**", "/api/v1/items/**")
                        .filters(f -> f
                                .filter(jwtFilter))
                        .uri(orderServiceUrl))
                .build();
    }
}
