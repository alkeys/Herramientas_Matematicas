package com.herramientas.v1.Derivadas.infra.adapter.out.math;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.herramientas.v1.Derivadas.application.port.out.DerivadasCalculatorPort;
import com.herramientas.v1.Derivadas.domain.exception.DerivacionInvalidaException;
import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.domain.model.MetodoDerivacion;
import com.herramientas.v1.Derivadas.domain.model.NumeroComplejo;
import com.herramientas.v1.Derivadas.domain.model.Punto;
import com.herramientas.v1.Derivadas.domain.model.TipoDiferenciaFinita;
import com.herramientas.v1.Derivadas.infra.adapter.out.math.ExpresionMatematicaParser.NodoExpresion;
import com.herramientas.v1.shared.exception.MathematicalOperationException;

import lombok.RequiredArgsConstructor;

/**
 * Adaptador de salida que implementa los 4 metodos de derivacion numerica:
 * 1. Diferencias finitas (progresiva, regresiva, central y 5 puntos)
 * 2. Interpolacion polinomica (polinomio de Lagrange derivado analiticamente)
 * 3. Extrapolacion de Richardson
 * 4. Derivada por paso complejo (tecnica avanzada sin error de cancelacion sustractiva)
 */
@Component
@RequiredArgsConstructor
public class DerivadasCalculatorAdapter implements DerivadasCalculatorPort {

    private final ExpresionMatematicaParser parser;

    @Override
    public Derivada diferenciasFinitas(String expresion, double x, double h, TipoDiferenciaFinita tipo) {
        NodoExpresion f = parser.parsear(expresion);
        double resultado;
        MetodoDerivacion metodo;
        String detalle;

        switch (tipo) {
            case PROGRESIVA -> {
                resultado = (f.evaluarReal(x + h) - f.evaluarReal(x)) / h;
                metodo = MetodoDerivacion.DIFERENCIAS_FINITAS_PROGRESIVA;
                detalle = "Diferencia finita progresiva: (f(x+h) - f(x)) / h [orden O(h)]";
            }
            case REGRESIVA -> {
                resultado = (f.evaluarReal(x) - f.evaluarReal(x - h)) / h;
                metodo = MetodoDerivacion.DIFERENCIAS_FINITAS_REGRESIVA;
                detalle = "Diferencia finita regresiva: (f(x) - f(x-h)) / h [orden O(h)]";
            }
            case CENTRAL -> {
                resultado = (f.evaluarReal(x + h) - f.evaluarReal(x - h)) / (2.0 * h);
                metodo = MetodoDerivacion.DIFERENCIAS_FINITAS_CENTRAL;
                detalle = "Diferencia finita central: (f(x+h) - f(x-h)) / (2h) [orden O(h^2)]";
            }
            case CINCO_PUNTOS -> {
                resultado = (-f.evaluarReal(x + 2.0 * h)
                        + 8.0 * f.evaluarReal(x + h)
                        - 8.0 * f.evaluarReal(x - h)
                        + f.evaluarReal(x - 2.0 * h)) / (12.0 * h);
                metodo = MetodoDerivacion.DIFERENCIAS_FINITAS_CINCO_PUNTOS;
                detalle = "Diferencia finita central de 5 puntos [orden O(h^4)]";
            }
            default -> throw new DerivacionInvalidaException("Tipo de diferencia finita no soportado: " + tipo);
        }

        validarResultadoFinito(resultado);
        return new Derivada(expresion, x, resultado, h, null, metodo, detalle);
    }

    @Override
    public Derivada interpolacionPolinomicaPorPuntos(List<Punto> puntos, double x) {
        int n = puntos.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (Double.compare(puntos.get(i).x(), puntos.get(j).x()) == 0) {
                    throw new DerivacionInvalidaException(
                            "Existen puntos con la misma coordenada x = " + puntos.get(i).x()
                                    + "; todos los nodos x deben ser distintos");
                }
            }
        }

        double derivada = derivadaPolinomioLagrange(puntos, x);
        validarResultadoFinito(derivada);

        int grado = n - 1;
        String detalle = String.format(
                "Derivada analitica del polinomio interpolador de Lagrange de grado %d (%d puntos)",
                grado, n);
        return new Derivada("Polinomio de Lagrange (" + n + " puntos)", x, derivada, null, null,
                MetodoDerivacion.INTERPOLACION_POLINOMICA, detalle);
    }

    @Override
    public Derivada interpolacionPolinomicaPorFuncion(String expresion, double x, double h, int grado) {
        NodoExpresion f = parser.parsear(expresion);
        List<Punto> nodos = new ArrayList<>(grado + 1);
        double mitad = grado / 2.0;

        for (int k = 0; k <= grado; k++) {
            double xk = x + (k - mitad) * h;
            double yk = f.evaluarReal(xk);
            nodos.add(new Punto(xk, yk));
        }

        double derivada = derivadaPolinomioLagrange(nodos, x);
        validarResultadoFinito(derivada);

        String detalle = String.format(
                "Interpolacion polinomica de Lagrange de grado %d sobre %d nodos centrados en x con paso h=%g",
                grado, grado + 1, h);
        return new Derivada(expresion, x, derivada, h, null, MetodoDerivacion.INTERPOLACION_POLINOMICA, detalle);
    }

    @Override
    public Derivada extrapolacionRichardson(String expresion, double x, double h, int niveles) {
        NodoExpresion f = parser.parsear(expresion);
        double[][] tabla = new double[niveles][niveles];

        for (int i = 0; i < niveles; i++) {
            double hi = h / Math.pow(2.0, i);
            tabla[i][0] = (f.evaluarReal(x + hi) - f.evaluarReal(x - hi)) / (2.0 * hi);

            double factor = 4.0;
            for (int j = 1; j <= i; j++) {
                tabla[i][j] = tabla[i][j - 1] + (tabla[i][j - 1] - tabla[i - 1][j - 1]) / (factor - 1.0);
                factor *= 4.0;
            }
        }

        double resultado = tabla[niveles - 1][niveles - 1];
        double errorEstimado = Math.abs(resultado - tabla[niveles - 1][niveles - 2]);
        validarResultadoFinito(resultado);

        String detalle = String.format(
                "Extrapolacion de Richardson con %d niveles sobre diferencias centrales [orden O(h^%d)]",
                niveles, 2 * niveles);
        return new Derivada(expresion, x, resultado, h, errorEstimado,
                MetodoDerivacion.EXTRAPOLACION_RICHARDSON, detalle);
    }

    @Override
    public Derivada pasoComplejo(String expresion, double x, double h) {
        NodoExpresion f = parser.parsear(expresion);
        NumeroComplejo z = new NumeroComplejo(x, h);
        NumeroComplejo evaluado = f.evaluarComplejo(z);

        double resultado = evaluado.imaginario() / h;
        validarResultadoFinito(resultado);

        String detalle = String.format(
                "Derivada por paso complejo: Im(f(x + i*h)) / h con h=%g (sin error de cancelacion sustractiva)",
                h);
        return new Derivada(expresion, x, resultado, h, null, MetodoDerivacion.PASO_COMPLEJO, detalle);
    }

    /**
     * Evalua P'(x) = sum_{i=0}^{n-1} y_i * L_i'(x) donde:
     * L_i'(x) = sum_{j != i} [ (1 / (x_i - x_j)) * prod_{k != i, k != j} ((x - x_k) / (x_i - x_k)) ]
     * Esta forma evita division por cero incluso cuando x coincide con un nodo x_m.
     */
    private double derivadaPolinomioLagrange(List<Punto> puntos, double x) {
        int n = puntos.size();
        double sumaTotal = 0.0;

        for (int i = 0; i < n; i++) {
            double xi = puntos.get(i).x();
            double yi = puntos.get(i).y();
            double derivadaLi = 0.0;

            for (int j = 0; j < n; j++) {
                if (j == i) {
                    continue;
                }
                double producto = 1.0 / (xi - puntos.get(j).x());
                for (int k = 0; k < n; k++) {
                    if (k == i || k == j) {
                        continue;
                    }
                    producto *= (x - puntos.get(k).x()) / (xi - puntos.get(k).x());
                }
                derivadaLi += producto;
            }
            sumaTotal += yi * derivadaLi;
        }
        return sumaTotal;
    }

    private void validarResultadoFinito(double resultado) {
        if (!Double.isFinite(resultado)) {
            throw new MathematicalOperationException(
                    "El calculo de la derivada produjo un valor no finito (NaN o Infinito)");
        }
    }
}
