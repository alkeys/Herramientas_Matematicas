package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RichardsonRequest(
        @Schema(description = "Funcion matematica f(x)", example = "ln(x^2 + 1)")
        @NotBlank(message = "La expresion f(x) es obligatoria")
        String expresion,

        @Schema(description = "Punto x donde se evalua la derivada", example = "2.0")
        @NotNull(message = "El punto x es obligatorio")
        Double x,

        @Schema(description = "Paso inicial h (opcional, por defecto 0.01)", example = "0.01")
        @Positive(message = "El paso h debe ser mayor a 0")
        Double h,

        @Schema(description = "Niveles de extrapolacion entre 2 y 10 (opcional, por defecto 4)", example = "4")
        @Min(value = 2, message = "Se requieren al menos 2 niveles")
        @Max(value = 10, message = "El maximo permitido es 10 niveles")
        Integer niveles) {
}
