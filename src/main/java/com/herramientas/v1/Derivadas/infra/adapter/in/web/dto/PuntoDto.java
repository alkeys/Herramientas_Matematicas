package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PuntoDto(
        @Schema(description = "Coordenada x", example = "1.0")
        @NotNull(message = "La coordenada x es obligatoria")
        Double x,

        @Schema(description = "Coordenada y = f(x)", example = "1.0")
        @NotNull(message = "La coordenada y es obligatoria")
        Double y) {
}
