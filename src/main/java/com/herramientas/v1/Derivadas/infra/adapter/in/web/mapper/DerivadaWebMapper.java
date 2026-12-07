package com.herramientas.v1.Derivadas.infra.adapter.in.web.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.domain.model.Punto;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.ComparacionDerivadasResponse;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.DerivadaResponse;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.PuntoDto;

/**
 * Mapper entre DTOs web y objetos de dominio del modulo Derivadas.
 */
@Component
public class DerivadaWebMapper {

    public DerivadaResponse toResponse(Derivada derivada) {
        return new DerivadaResponse(
                derivada.expresion(),
                derivada.puntoX(),
                derivada.resultado(),
                derivada.pasoH(),
                derivada.errorEstimado(),
                derivada.metodo(),
                derivada.detalle());
    }

    public List<Punto> toPuntosDomain(List<PuntoDto> puntos) {
        return puntos.stream()
                .map(p -> new Punto(p.x(), p.y()))
                .toList();
    }

    public ComparacionDerivadasResponse toComparacionResponse(String expresion, Double x, List<Derivada> derivadas) {
        List<DerivadaResponse> responses = derivadas.stream()
                .map(this::toResponse)
                .toList();
        return new ComparacionDerivadasResponse(expresion, x, responses);
    }
}
