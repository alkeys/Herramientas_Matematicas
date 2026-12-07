package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CompararDerivadasRequest(
        @Schema(description = "Funcion matematica f(x) a comparar con los 4 metodos", example = "exp(x) * sin(x)")
        @NotBlank(message = "La expresion f(x) es obligatoria")
        String expresion,

        @Schema(description = "Punto x donde se evalua la derivada", example = "1.5")
        @NotNull(message = "El punto x es obligatorio")
        Double x,

        @Schema(description = "Paso h opcional para diferencias finitas, interpolacion y Richardson", example = "0.001")
        @Positive(message = "El paso h debe ser mayor a 0")
        Double h) {
}
