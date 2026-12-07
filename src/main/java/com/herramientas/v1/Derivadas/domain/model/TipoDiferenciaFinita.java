package com.herramientas.v1.Derivadas.domain.model;

/**
 * Variantes del metodo de diferencias finitas.
 */
public enum TipoDiferenciaFinita {
    /** (f(x + h) - f(x)) / h  -- Error O(h) */
    PROGRESIVA,
    /** (f(x) - f(x - h)) / h  -- Error O(h) */
    REGRESIVA,
    /** (f(x + h) - f(x - h)) / (2h)  -- Error O(h^2) */
    CENTRAL,
    /** (-f(x + 2h) + 8f(x + h) - 8f(x - h) + f(x - 2h)) / (12h)  -- Error O(h^4) */
    CINCO_PUNTOS
}
