package com.herramientas.v1.Derivadas.application.port.in;

import java.util.List;

import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.domain.model.Punto;

/**
 * Caso de uso: derivacion numerica mediante interpolacion polinomica (Lagrange).
 */
public interface InterpolacionPolinomicaCase {
    Derivada calcularPorPuntos(List<Punto> puntos, Double x);

    Derivada calcularPorFuncion(String expresion, Double x, Double h, Integer grado);
}
