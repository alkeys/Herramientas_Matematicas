package com.herramientas.v1.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza cuando la solicitud contiene datos o parametros invalidos (400).
 */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message, cause);
    }
}
