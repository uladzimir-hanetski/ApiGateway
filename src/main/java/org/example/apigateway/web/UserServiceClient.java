package org.example.apigateway.web;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.example.apigateway.dto.UserRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UserServiceClient {
    private final WebClient webClient;

    @Value("${USER_SERVICE_URL}")
    private String userServiceUrl;

    @Value("${USERS_PATH}")
    private String usersPath;

    public Mono<JsonNode> createUser(UserRequest userRequest) {
        return webClient.post()
                .uri(UriComponentsBuilder.fromUriString(userServiceUrl)
                        .path(usersPath)
                        .toUriString())
                .bodyValue(userRequest)
                .retrieve()
                .bodyToMono(JsonNode.class);
    }

    public Mono<Object> deleteUser(String userId) {
        return webClient.delete()
                .uri(UriComponentsBuilder.fromUriString(userServiceUrl)
                        .path(usersPath)
                        .pathSegment(userId)
                        .toUriString())
                .retrieve()
                .bodyToMono(Object.class);
    }
}
