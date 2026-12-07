package com.herramientas.v1.Derivadas.infra.adapter.in.web.dto;

import java.util.List;

public record ComparacionDerivadasResponse(
        String expresion,
        Double puntoX,
        List<DerivadaResponse> resultados) {
}
