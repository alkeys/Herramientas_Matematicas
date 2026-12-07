package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InterpolacionPuntosRequest(
        @Schema(description = "Lista de puntos (x, y) conocidos (entre 2 y 20 puntos con x distintos)")
        @NotEmpty(message = "La lista de puntos es obligatoria")
        @Size(min = 2, max = 20, message = "Debe proporcionar entre 2 y 20 puntos")
        List<@Valid PuntoDto> puntos,

        @Schema(description = "Punto x donde se evalua la derivada del polinomio interpolador", example = "2.0")
        @NotNull(message = "El punto x es obligatorio")
        Double x) {
}
