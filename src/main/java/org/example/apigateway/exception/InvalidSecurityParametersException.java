package org.example.apigateway.exception;

public class InvalidSecurityParametersException extends RuntimeException {
    public InvalidSecurityParametersException(String message) {
        super(message);
    }
}
