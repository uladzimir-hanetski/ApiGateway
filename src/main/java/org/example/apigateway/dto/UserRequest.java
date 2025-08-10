package org.example.apigateway.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserRequest {
    private String name;
    private String surname;
    private LocalDate birthDate;
    private String email;
}
