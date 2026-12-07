package com.herramientas.v1.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza cuando se intenta crear un recurso que ya existe o genera conflicto (409).
 */
public class ResourceAlreadyExistsException extends ApiException {

    public ResourceAlreadyExistsException(String message) {
        super(HttpStatus.CONFLICT, "RESOURCE_ALREADY_EXISTS", message);
    }

    public ResourceAlreadyExistsException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.CONFLICT, "RESOURCE_ALREADY_EXISTS",
                String.format("%s ya existe con %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
