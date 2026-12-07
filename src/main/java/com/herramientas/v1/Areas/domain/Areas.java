package com.herramientas.v1.Areas.domain;

import com.herramientas.v1.shared.exception.DomainValidationException;

/**
 * Objeto de dominio Areas que representa el area de una figura geometrica.
 *
 * @param area_m2 valor del area en metros cuadrados
 * @param nombre  nombre descriptivo de la figura
 */
public record Areas(
        Double area_m2,
        String nombre) {

    private static final String DEFAULT_NAME = "Area 0";

    // Constructor compacto: valida siempre que se cree un Areas
    public Areas {
        if (area_m2 == null || !Double.isFinite(area_m2) || area_m2 <= 0) {
            throw new DomainValidationException("El area debe ser un numero finito mayor a 0");
        }
        if (nombre == null || nombre.isBlank()) {
            nombre = DEFAULT_NAME;
        }
    }

    // Constructor auxiliar de 1 parametro
    public Areas(Double area_m2) {
        this(area_m2, DEFAULT_NAME);
    }

    public boolean isDefaultName() {
        return DEFAULT_NAME.equals(nombre);
    }

    public boolean isDefaultArea() {
        return area_m2 == null;
    }
}