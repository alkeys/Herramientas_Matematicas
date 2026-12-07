package com.herramientas.v1.Derivadas.domain.model;

import com.herramientas.v1.Derivadas.domain.exception.DerivacionInvalidaException;

/**
 * Punto bidimensional (x, y) usado en interpolacion polinomica.
 */
public record Punto(Double x, Double y) {

    public Punto {
        if (x == null || !Double.isFinite(x)) {
            throw new DerivacionInvalidaException("La coordenada x del punto debe ser un numero finito");
        }
        if (y == null || !Double.isFinite(y)) {
            throw new DerivacionInvalidaException("La coordenada y del punto debe ser un numero finito");
        }
    }
}
