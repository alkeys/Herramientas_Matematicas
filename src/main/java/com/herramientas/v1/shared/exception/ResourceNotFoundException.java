package com.herramientas.v1.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza cuando un recurso solicitado no existe (404).
 */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message);
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                String.format("%s no encontrado con %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
