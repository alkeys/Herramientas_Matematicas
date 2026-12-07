package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.herramientas.v1.Derivadas.domain.model.MetodoDerivacion;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DerivadaResponse(
        String expresion,
        Double puntoX,
        Double resultado,
        Double pasoH,
        Double errorEstimado,
        MetodoDerivacion metodo,
        String detalle) {
}
