package com.herramientas.v1.Areas.infra.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.herramientas.v1.Areas.application.port.in.CirculoCase;
import com.herramientas.v1.Areas.application.port.in.CuadradoCase;
import com.herramientas.v1.Areas.application.port.in.RectanguloCase;
import com.herramientas.v1.Areas.application.port.in.TrianguloCase;
import com.herramientas.v1.Areas.infra.adapter.in.web.dto.AreaResponse;
import com.herramientas.v1.Areas.infra.adapter.in.web.dto.CirculoRequest;
import com.herramientas.v1.Areas.infra.adapter.in.web.dto.CuadradoRequest;
import com.herramientas.v1.Areas.infra.adapter.in.web.dto.RectanguloRequest;
import com.herramientas.v1.Areas.infra.adapter.in.web.dto.TrianguloRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controlador REST de areas para calcular el area de figuras geometricas.
 */
@RestController
@RequestMapping("/areas")
@RequiredArgsConstructor
@Tag(name = "Areas", description = "Calculo de areas de figuras geometricas")
public class AreaController {

    private final CuadradoCase cuadradoCase;
    private final CirculoCase circuloCase;
    private final TrianguloCase trianguloCase;
    private final RectanguloCase rectanguloCase;

    @PostMapping("/area-cuadrado")
    @Operation(summary = "Calcular area de un cuadrado")
    public ResponseEntity<AreaResponse> calculateAreaSquare(@Valid @RequestBody CuadradoRequest request) {
        return ResponseEntity.ok(AreaResponse.fromDomain(cuadradoCase.calculateAreaSquare(request.lado())));
    }

    @PostMapping("/area-circulo")
    @Operation(summary = "Calcular area de un circulo")
    public ResponseEntity<AreaResponse> calculateAreaCircle(@Valid @RequestBody CirculoRequest request) {
        return ResponseEntity.ok(AreaResponse.fromDomain(circuloCase.calculateAreaCircle(request.radio())));
    }

    @PostMapping("/area-triangulo")
    @Operation(summary = "Calcular area de un triangulo")
    public ResponseEntity<AreaResponse> calculateAreaTriangle(@Valid @RequestBody TrianguloRequest request) {
        return ResponseEntity.ok(
                AreaResponse.fromDomain(trianguloCase.calculateAreaTriangle(request.base(), request.altura())));
    }

    @PostMapping("/area-rectangulo")
    @Operation(summary = "Calcular area de un rectangulo")
    public ResponseEntity<AreaResponse> calculateAreaRectangle(@Valid @RequestBody RectanguloRequest request) {
        return ResponseEntity.ok(
                AreaResponse.fromDomain(rectanguloCase.calculateAreaRectangle(request.base(), request.altura())));
    }
}