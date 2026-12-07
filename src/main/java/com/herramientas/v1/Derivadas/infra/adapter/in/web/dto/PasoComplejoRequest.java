package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PasoComplejoRequest(
        @Schema(description = "Funcion matematica analitica f(x)", example = "exp(x) / (sin(x)^3 + cos(x)^3)")
        @NotBlank(message = "La expresion f(x) es obligatoria")
        String expresion,

        @Schema(description = "Punto x donde se evalua la derivada", example = "1.5")
        @NotNull(message = "El punto x es obligatorio")
        Double x,

        @Schema(description = "Paso imaginario h (opcional, por defecto 1e-20)", example = "1e-20")
        @Positive(message = "El paso h debe ser mayor a 0")
        Double h) {
}
