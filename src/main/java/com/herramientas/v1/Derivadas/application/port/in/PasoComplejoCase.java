package com.herramientas.v1.Derivadas.application.port.in;

import com.herramientas.v1.Derivadas.domain.model.Derivada;

/**
 * Caso de uso: derivacion numerica por paso complejo (tecnica avanzada).
 */
public interface PasoComplejoCase {
    Derivada calcularPasoComplejo(String expresion, Double x, Double h);
}
