package com.github.login_service.exception;

import org.springframework.http.HttpStatus;

/** Error de autenticación con el código HTTP que debe devolverse al cliente. */
public class AuthException extends RuntimeException {

    private final HttpStatus status;

    public AuthException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
