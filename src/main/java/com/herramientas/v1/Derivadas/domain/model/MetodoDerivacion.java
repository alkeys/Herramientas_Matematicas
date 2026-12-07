package com.herramientas.v1.Derivadas.domain.model;

/**
 * Metodos de derivacion numerica disponibles en el modulo.
 */
public enum MetodoDerivacion {
    DIFERENCIAS_FINITAS_PROGRESIVA,
    DIFERENCIAS_FINITAS_REGRESIVA,
    DIFERENCIAS_FINITAS_CENTRAL,
    DIFERENCIAS_FINITAS_CINCO_PUNTOS,
    INTERPOLACION_POLINOMICA,
    EXTRAPOLACION_RICHARDSON,
    PASO_COMPLEJO
}
