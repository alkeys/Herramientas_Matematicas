package com.herramientas.v1.Areas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CuadradoRequest(
        @Schema(description = "Longitud del lado del cuadrado", example = "5.0")
        @NotNull(message = "El lado es obligatorio")
        @Positive(message = "El lado debe ser mayor a 0")
        Double lado) {
}
