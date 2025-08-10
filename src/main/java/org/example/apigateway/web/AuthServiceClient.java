package org.example.apigateway.web;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.example.apigateway.dto.AuthRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AuthServiceClient {
    private final WebClient webClient;

    @Value("${AUTH_SERVICE_URL}")
    private String authServiceUrl;

    @Value("${REGISTER_PATH}")
    private String registerUrl;

    public Mono<JsonNode> registerUser(AuthRequest authRequest, String id) {
        return webClient.post()
                .uri(UriComponentsBuilder.fromUriString(authServiceUrl)
                        .path(registerUrl)
                        .pathSegment(id)
                        .toUriString())
                .bodyValue(authRequest)
                .retrieve()
                .bodyToMono(JsonNode.class);
    }
}
