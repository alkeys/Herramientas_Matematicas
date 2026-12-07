package com.herramientas.v1.Derivadas.application.port.out;

import java.util.List;

import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.domain.model.Punto;
import com.herramientas.v1.Derivadas.domain.model.TipoDiferenciaFinita;

/**
 * Puerto de salida para el motor de calculo numerico de derivadas.
 */
public interface DerivadasCalculatorPort {

    Derivada diferenciasFinitas(String expresion, double x, double h, TipoDiferenciaFinita tipo);

    Derivada interpolacionPolinomicaPorPuntos(List<Punto> puntos, double x);

    Derivada interpolacionPolinomicaPorFuncion(String expresion, double x, double h, int grado);

    Derivada extrapolacionRichardson(String expresion, double x, double h, int niveles);

    Derivada pasoComplejo(String expresion, double x, double h);
}
