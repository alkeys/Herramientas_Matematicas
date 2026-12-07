package com.herramientas.v1.Derivadas.application.port.in;

import com.herramientas.v1.Derivadas.domain.model.Derivada;

/**
 * Caso de uso: derivacion numerica mediante extrapolacion de Richardson.
 */
public interface ExtrapolacionRichardsonCase {
    Derivada calcularRichardson(String expresion, Double x, Double h, Integer niveles);
}
