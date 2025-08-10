package org.example.apigateway.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class RegisterResponse {
    private String accessToken;
    private String refreshToken;

    private UUID id;
    private String name;
    private String surname;
    private String email;
    private LocalDate birthDate;
}
