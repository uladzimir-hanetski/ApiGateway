package org.example.apigateway.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import lombok.RequiredArgsConstructor;
import org.example.apigateway.dto.AuthRequest;
import org.example.apigateway.dto.RegisterResponse;
import org.example.apigateway.dto.UserRequest;
import org.example.apigateway.exception.InvalidJsonStructureException;
import org.example.apigateway.web.AuthServiceClient;
import org.example.apigateway.web.UserServiceClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final ObjectMapper objectMapper;
    private final UserServiceClient userServiceClient;
    private final AuthServiceClient authServiceClient;

    public Mono<ResponseEntity<Object>> registerUser(JsonNode registerRequest) {
        try {
            AuthRequest authRequest = objectMapper.treeToValue(registerRequest, AuthRequest.class);
            UserRequest userRequest = objectMapper.treeToValue(registerRequest, UserRequest.class);

            return userServiceClient.createUser(userRequest)
                    .flatMap(userResponse -> authServiceClient.registerUser(authRequest,
                                    userResponse.get("id").asText())
                            .flatMap(authResponse -> {
                                RegisterResponse registerResponse = new RegisterResponse();
                                ObjectReader updater = objectMapper.readerForUpdating(registerResponse);

                                try {
                                    updater.readValue(authResponse);
                                    updater.readValue(userResponse);
                                } catch (IOException e) {
                                    return Mono.error(new InvalidJsonStructureException(e.getMessage()));
                                }

                                return Mono.just(ResponseEntity.status(HttpStatus.CREATED)
                                        .body((Object) registerResponse));
                            })
                            .onErrorResume(e -> handleUserDeletion(userResponse, e)))
                    .onErrorResume(this::handleServiceError);
        } catch (IOException ex) {
            return Mono.error(new InvalidJsonStructureException(ex.getMessage()));
        }
    }

    private Mono<ResponseEntity<Object>> handleUserDeletion(JsonNode userResponse, Throwable e) {
        return userServiceClient.deleteUser(userResponse.get("id").asText())
                .then(handleServiceError(e));
    }

    private Mono<ResponseEntity<Object>> handleServiceError(Throwable error) {
        WebClientResponseException ex = (WebClientResponseException) error;

        return Mono.just(ResponseEntity
                .status(ex.getStatusCode())
                .body(ex.getResponseBodyAsByteArray()));
    }
}
