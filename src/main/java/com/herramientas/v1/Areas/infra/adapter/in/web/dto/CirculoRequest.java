package com.herramientas.v1.Areas.infra.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CirculoRequest(
        @Schema(description = "Radio del circulo", example = "3.0")
        @NotNull(message = "El radio es obligatorio")
        @Positive(message = "El radio debe ser mayor a 0")
        Double radio) {
}
