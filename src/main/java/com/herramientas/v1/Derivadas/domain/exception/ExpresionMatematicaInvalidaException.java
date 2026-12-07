package com.herramientas.v1.Derivadas.domain.exception;

import com.herramientas.v1.shared.exception.MathematicalOperationException;

/**
 * Se lanza cuando una expresion matematica tiene sintaxis invalida o funciones desconocidas.
 */
public class ExpresionMatematicaInvalidaException extends MathematicalOperationException {

    public ExpresionMatematicaInvalidaException(String message) {
        super(message);
    }

    public ExpresionMatematicaInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
