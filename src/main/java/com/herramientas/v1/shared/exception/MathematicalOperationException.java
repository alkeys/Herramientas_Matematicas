package com.herramientas.v1.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza ante errores de calculo matematico: division entre cero, NaN/Infinito,
 * limites de integracion invalidos, expresion invalida o integral divergente (422).
 */
public class MathematicalOperationException extends ApiException {

    public MathematicalOperationException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "MATHEMATICAL_ERROR", message);
    }

    public MathematicalOperationException(String message, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "MATHEMATICAL_ERROR", message, cause);
    }
}
