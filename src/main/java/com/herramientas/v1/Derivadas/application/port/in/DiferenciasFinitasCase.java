package com.herramientas.v1.Derivadas.application.port.in;

import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.domain.model.TipoDiferenciaFinita;

/**
 * Caso de uso: derivacion numerica mediante diferencias finitas.
 */
public interface DiferenciasFinitasCase {
    Derivada calcularDiferenciasFinitas(String expresion, Double x, Double h, TipoDiferenciaFinita tipo);
}
