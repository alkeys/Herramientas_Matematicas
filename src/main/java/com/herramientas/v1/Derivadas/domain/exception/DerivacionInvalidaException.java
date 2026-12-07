package com.herramientas.v1.Derivadas.domain.exception;

import com.herramientas.v1.shared.exception.DomainValidationException;

/**
 * Se lanza cuando los parametros de derivacion violan reglas del dominio
 * (por ejemplo h <= 0, menos de 2 puntos o nodos x duplicados).
 */
public class DerivacionInvalidaException extends DomainValidationException {

    public DerivacionInvalidaException(String message) {
        super(message);
    }
}
