package com.herramientas.v1.Areas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RectanguloRequest(
        @Schema(description = "Base del rectangulo", example = "8.0")
        @NotNull(message = "La base es obligatoria")
        @Positive(message = "La base debe ser mayor a 0")
        Double base,

        @Schema(description = "Altura del rectangulo", example = "3.0")
        @NotNull(message = "La altura es obligatoria")
        @Positive(message = "La altura debe ser mayor a 0")
        Double altura) {
}
