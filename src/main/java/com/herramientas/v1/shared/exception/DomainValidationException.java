package com.herramientas.v1.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza cuando se incumple una regla de negocio o invariante del dominio (422).
 */
public class DomainValidationException extends ApiException {

    public DomainValidationException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "DOMAIN_VALIDATION_ERROR", message);
    }

    public DomainValidationException(String message, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "DOMAIN_VALIDATION_ERROR", message, cause);
    }
}
