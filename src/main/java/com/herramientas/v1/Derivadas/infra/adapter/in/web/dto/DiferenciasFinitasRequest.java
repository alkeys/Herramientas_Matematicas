package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import com.herramientas.v1.Derivadas.domain.model.TipoDiferenciaFinita;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DiferenciasFinitasRequest(
        @Schema(description = "Funcion matematica f(x)", example = "sin(x) + x^3")
        @NotBlank(message = "La expresion f(x) es obligatoria")
        String expresion,

        @Schema(description = "Punto x donde se evalua la derivada", example = "1.5")
        @NotNull(message = "El punto x es obligatorio")
        Double x,

        @Schema(description = "Tamano de paso h (opcional, por defecto 1e-5)", example = "0.00001")
        @Positive(message = "El paso h debe ser mayor a 0")
        Double h,

        @Schema(description = "Variante: PROGRESIVA, REGRESIVA, CENTRAL o CINCO_PUNTOS (por defecto CENTRAL)", example = "CENTRAL")
        TipoDiferenciaFinita tipo) {
}
