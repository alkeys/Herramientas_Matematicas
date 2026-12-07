package com.herramientas.v1.Derivadas.application.port.in;

import java.util.List;

import com.herramientas.v1.Derivadas.domain.model.Derivada;

/**
 * Caso de uso: comparar los 4 metodos de derivacion numerica para la misma funcion y punto.
 */
public interface CompararMetodosDerivacionCase {
    List<Derivada> compararTodos(String expresion, Double x, Double h);
}
