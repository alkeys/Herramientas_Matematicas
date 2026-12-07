package com.herramientas.v1.Derivadas.domain.model;

import com.herramientas.v1.Derivadas.domain.exception.DerivacionInvalidaException;

/**
 * Objeto de dominio que representa el resultado de una derivacion numerica.
 */
public record Derivada(
        String expresion,
        Double puntoX,
        Double resultado,
        Double pasoH,
        Double errorEstimado,
        MetodoDerivacion metodo,
        String detalle) {

    public Derivada {
        if (puntoX == null || !Double.isFinite(puntoX)) {
            throw new DerivacionInvalidaException("El punto x debe ser un numero finito");
        }
        if (resultado == null || !Double.isFinite(resultado)) {
            throw new DerivacionInvalidaException("El resultado de la derivada no es finito");
        }
        if (metodo == null) {
            throw new DerivacionInvalidaException("El metodo de derivacion es obligatorio");
        }
    }
}
