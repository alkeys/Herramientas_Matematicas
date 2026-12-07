package com.herramientas.v1.Areas.infra.adapter.out.persistencie.jpa;

import org.springframework.stereotype.Component;

import com.herramientas.v1.Areas.application.port.out.AreasRepositoryPort;
import com.herramientas.v1.Areas.domain.Areas;

import lombok.RequiredArgsConstructor;

@Component // esto es para que spring lo reconozca como componente
@RequiredArgsConstructor
/**
 * Adaptador de repositorio de areas que implementa los metodos para calcular
 * las areas de las diferentes figuras geometricas en este caso
 * se ocupa Math.PI y Math.pow para realizar los calculos
 * AreasRepositoryAdapter
 */
public class AreasRepositoryAdapter implements AreasRepositoryPort {

    @Override
    public Areas AreaSquare(Double side) {
        return new Areas(side * side, "Area del cuadrado");
    }

    @Override
    public Areas AreaTriangule(Double base, Double height) {
        return new Areas((base * height) / 2, "Area del triangulo");
    }

    @Override
    public Areas AreaCircle(Double radio) {
        return new Areas(Math.PI * Math.pow(radio, 2), "Area del circulo");
    }

    @Override
    public Areas AreaRectangle(Double base, Double height) {
        return new Areas(base * height, "Area del rectangulo");
    }

}
