package com.herramientas.v1.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza cuando el usuario no esta autenticado o las credenciales/token son invalidos (401).
 */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }
}
