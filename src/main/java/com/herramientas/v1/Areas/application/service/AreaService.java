package com.herramientas.v1.Areas.application.service;

import org.springframework.stereotype.Service;

import com.herramientas.v1.Areas.application.port.in.CirculoCase;
import com.herramientas.v1.Areas.application.port.in.CuadradoCase;
import com.herramientas.v1.Areas.application.port.in.RectanguloCase;
import com.herramientas.v1.Areas.application.port.in.TrianguloCase;
import com.herramientas.v1.Areas.application.port.out.AreasRepositoryPort;
import com.herramientas.v1.Areas.domain.Areas;
import com.herramientas.v1.shared.exception.DomainValidationException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

/**
 * Servicio para el calculo de areas de figuras geometricas:
 * cuadrado, circulo, triangulo y rectangulo.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AreaService implements CuadradoCase, CirculoCase, TrianguloCase, RectanguloCase {

    private final AreasRepositoryPort areasRepositoryPort;

    @Override
    public Areas calculateAreaSquare(Double side) {
        validarPositivo(side, "El lado");
        return areasRepositoryPort.AreaSquare(side);
    }

    @Override
    public Areas calculateAreaCircle(Double radius) {
        validarPositivo(radius, "El radio");
        return areasRepositoryPort.AreaCircle(radius);
    }

    @Override
    public Areas calculateAreaTriangle(Double base, Double height) {
        validarPositivo(base, "La base");
        validarPositivo(height, "La altura");
        return areasRepositoryPort.AreaTriangule(base, height);
    }

    @Override
    public Areas calculateAreaRectangle(Double base, Double height) {
        validarPositivo(base, "La base");
        validarPositivo(height, "La altura");
        return areasRepositoryPort.AreaRectangle(base, height);
    }

    private void validarPositivo(Double valor, String campo) {
        if (valor == null || !Double.isFinite(valor) || valor <= 0) {
            throw new DomainValidationException(campo + " debe ser un numero finito mayor a 0");
        }
    }

}
