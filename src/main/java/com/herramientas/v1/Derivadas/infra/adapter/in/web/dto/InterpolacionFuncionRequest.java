package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InterpolacionFuncionRequest(
        @Schema(description = "Funcion matematica f(x)", example = "exp(x) * cos(x)")
        @NotBlank(message = "La expresion f(x) es obligatoria")
        String expresion,

        @Schema(description = "Punto x donde se evalua la derivada", example = "1.0")
        @NotNull(message = "El punto x es obligatorio")
        Double x,

        @Schema(description = "Espaciado h entre nodos (opcional, por defecto 0.01)", example = "0.01")
        @Positive(message = "El paso h debe ser mayor a 0")
        Double h,

        @Schema(description = "Grado del polinomio interpolador entre 1 y 12 (opcional, por defecto 4)", example = "4")
        @Min(value = 1, message = "El grado minimo es 1")
        @Max(value = 12, message = "El grado maximo es 12")
        Integer grado) {
}
