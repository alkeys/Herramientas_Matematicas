package com.herramientas.v1.Derivadas.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.herramientas.v1.Derivadas.application.port.in.CompararMetodosDerivacionCase;
import com.herramientas.v1.Derivadas.application.port.in.DiferenciasFinitasCase;
import com.herramientas.v1.Derivadas.application.port.in.ExtrapolacionRichardsonCase;
import com.herramientas.v1.Derivadas.application.port.in.InterpolacionPolinomicaCase;
import com.herramientas.v1.Derivadas.application.port.in.PasoComplejoCase;
import com.herramientas.v1.Derivadas.application.port.out.DerivadasCalculatorPort;
import com.herramientas.v1.Derivadas.domain.exception.DerivacionInvalidaException;
import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.domain.model.Punto;
import com.herramientas.v1.Derivadas.domain.model.TipoDiferenciaFinita;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de aplicacion que orquesta todos los casos de uso de derivacion numerica.
 */
@Service
@RequiredArgsConstructor
public class DerivadasService implements
        DiferenciasFinitasCase,
        InterpolacionPolinomicaCase,
        ExtrapolacionRichardsonCase,
        PasoComplejoCase,
        CompararMetodosDerivacionCase {

    private static final double DEFAULT_H_DIFERENCIAS = 1e-5;
    private static final double DEFAULT_H_INTERPOLACION = 1e-2;
    private static final double DEFAULT_H_RICHARDSON = 1e-2;
    private static final double DEFAULT_H_PASO_COMPLEJO = 1e-20;
    private static final int DEFAULT_GRADO_POLINOMIO = 4;
    private static final int DEFAULT_NIVELES_RICHARDSON = 4;

    private final DerivadasCalculatorPort calculatorPort;

    @Override
    public Derivada calcularDiferenciasFinitas(String expresion, Double x, Double h, TipoDiferenciaFinita tipo) {
        validarExpresionYPunto(expresion, x);
        double paso = resolverPaso(h, DEFAULT_H_DIFERENCIAS);
        TipoDiferenciaFinita variante = tipo != null ? tipo : TipoDiferenciaFinita.CENTRAL;
        return calculatorPort.diferenciasFinitas(expresion.trim(), x, paso, variante);
    }

    @Override
    public Derivada calcularPorPuntos(List<Punto> puntos, Double x) {
        validarPuntoFinito(x);
        if (puntos == null || puntos.size() < 2) {
            throw new DerivacionInvalidaException(
                    "Se requieren al menos 2 puntos (x, y) para la interpolacion polinomica");
        }
        if (puntos.size() > 20) {
            throw new DerivacionInvalidaException(
                    "El numero maximo de puntos permitido para interpolacion polinomica es 20");
        }
        return calculatorPort.interpolacionPolinomicaPorPuntos(puntos, x);
    }

    @Override
    public Derivada calcularPorFuncion(String expresion, Double x, Double h, Integer grado) {
        validarExpresionYPunto(expresion, x);
        double paso = resolverPaso(h, DEFAULT_H_INTERPOLACION);
        int g = grado != null ? grado : DEFAULT_GRADO_POLINOMIO;
        if (g < 1 || g > 12) {
            throw new DerivacionInvalidaException("El grado del polinomio debe estar entre 1 y 12");
        }
        return calculatorPort.interpolacionPolinomicaPorFuncion(expresion.trim(), x, paso, g);
    }

    @Override
    public Derivada calcularRichardson(String expresion, Double x, Double h, Integer niveles) {
        validarExpresionYPunto(expresion, x);
        double paso = resolverPaso(h, DEFAULT_H_RICHARDSON);
        int n = niveles != null ? niveles : DEFAULT_NIVELES_RICHARDSON;
        if (n < 2 || n > 10) {
            throw new DerivacionInvalidaException(
                    "El numero de niveles para extrapolacion de Richardson debe estar entre 2 y 10");
        }
        return calculatorPort.extrapolacionRichardson(expresion.trim(), x, paso, n);
    }

    @Override
    public Derivada calcularPasoComplejo(String expresion, Double x, Double h) {
        validarExpresionYPunto(expresion, x);
        double paso = resolverPaso(h, DEFAULT_H_PASO_COMPLEJO);
        return calculatorPort.pasoComplejo(expresion.trim(), x, paso);
    }

    @Override
    public List<Derivada> compararTodos(String expresion, Double x, Double h) {
        validarExpresionYPunto(expresion, x);
        String expr = expresion.trim();
        double pasoFD = resolverPaso(h, DEFAULT_H_DIFERENCIAS);
        double pasoInterp = resolverPaso(h, DEFAULT_H_INTERPOLACION);
        double pasoRich = resolverPaso(h, DEFAULT_H_RICHARDSON);

        return List.of(
                calculatorPort.diferenciasFinitas(expr, x, pasoFD, TipoDiferenciaFinita.CENTRAL),
                calculatorPort.interpolacionPolinomicaPorFuncion(expr, x, pasoInterp, DEFAULT_GRADO_POLINOMIO),
                calculatorPort.extrapolacionRichardson(expr, x, pasoRich, DEFAULT_NIVELES_RICHARDSON),
                calculatorPort.pasoComplejo(expr, x, DEFAULT_H_PASO_COMPLEJO));
    }

    private void validarExpresionYPunto(String expresion, Double x) {
        if (expresion == null || expresion.isBlank()) {
            throw new DerivacionInvalidaException("La expresion matematica f(x) es obligatoria");
        }
        validarPuntoFinito(x);
    }

    private void validarPuntoFinito(Double x) {
        if (x == null || !Double.isFinite(x)) {
            throw new DerivacionInvalidaException("El punto x debe ser un numero finito");
        }
    }

    private double resolverPaso(Double h, double defaultH) {
        double paso = h != null ? h : defaultH;
        if (!Double.isFinite(paso) || paso <= 0.0) {
            throw new DerivacionInvalidaException("El tamano de paso h debe ser un numero finito mayor a 0");
        }
        return paso;
    }
}
