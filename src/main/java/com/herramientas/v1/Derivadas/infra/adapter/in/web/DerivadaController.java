package com.herramientas.v1.Derivadas.infra.adapter.in.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.herramientas.v1.Derivadas.application.port.in.CompararMetodosDerivacionCase;
import com.herramientas.v1.Derivadas.application.port.in.DiferenciasFinitasCase;
import com.herramientas.v1.Derivadas.application.port.in.ExtrapolacionRichardsonCase;
import com.herramientas.v1.Derivadas.application.port.in.InterpolacionPolinomicaCase;
import com.herramientas.v1.Derivadas.application.port.in.PasoComplejoCase;
import com.herramientas.v1.Derivadas.domain.model.Derivada;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.ComparacionDerivadasResponse;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.CompararDerivadasRequest;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.DerivadaResponse;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.DiferenciasFinitasRequest;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.InterpolacionFuncionRequest;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.InterpolacionPuntosRequest;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.PasoComplejoRequest;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.dto.RichardsonRequest;
import com.herramientas.v1.Derivadas.infra.adapter.in.web.mapper.DerivadaWebMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controlador REST para derivacion numerica con 4 metodos:
 * diferencias finitas, interpolacion polinomica, extrapolacion de Richardson y paso complejo.
 */
@RestController
@RequestMapping("/derivadas")
@RequiredArgsConstructor
@Tag(name = "Derivadas", description = "Derivacion numerica: diferencias finitas, interpolacion polinomica, Richardson y paso complejo")
public class DerivadaController {

    private final DiferenciasFinitasCase diferenciasFinitasCase;
    private final InterpolacionPolinomicaCase interpolacionPolinomicaCase;
    private final ExtrapolacionRichardsonCase extrapolacionRichardsonCase;
    private final PasoComplejoCase pasoComplejoCase;
    private final CompararMetodosDerivacionCase compararMetodosCase;
    private final DerivadaWebMapper mapper;

    @PostMapping("/diferencias-finitas")
    @Operation(summary = "Calcular derivada por diferencias finitas",
            description = "Soporta variantes PROGRESIVA, REGRESIVA, CENTRAL (por defecto) y CINCO_PUNTOS")
    public ResponseEntity<DerivadaResponse> diferenciasFinitas(@Valid @RequestBody DiferenciasFinitasRequest request) {
        Derivada result = diferenciasFinitasCase.calcularDiferenciasFinitas(
                request.expresion(), request.x(), request.h(), request.tipo());
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @PostMapping("/interpolacion-polinomica")
    @Operation(summary = "Calcular derivada por interpolacion polinomica (Lagrange) a partir de puntos (x, y)")
    public ResponseEntity<DerivadaResponse> interpolacionPorPuntos(
            @Valid @RequestBody InterpolacionPuntosRequest request) {
        Derivada result = interpolacionPolinomicaCase.calcularPorPuntos(
                mapper.toPuntosDomain(request.puntos()), request.x());
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @PostMapping("/interpolacion-polinomica/funcion")
    @Operation(summary = "Calcular derivada por interpolacion polinomica (Lagrange) muestreando una funcion f(x)")
    public ResponseEntity<DerivadaResponse> interpolacionPorFuncion(
            @Valid @RequestBody InterpolacionFuncionRequest request) {
        Derivada result = interpolacionPolinomicaCase.calcularPorFuncion(
                request.expresion(), request.x(), request.h(), request.grado());
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @PostMapping("/richardson")
    @Operation(summary = "Calcular derivada por extrapolacion de Richardson",
            description = "Aplica extrapolacion recursiva de Richardson sobre diferencias finitas centrales")
    public ResponseEntity<DerivadaResponse> extrapolacionRichardson(@Valid @RequestBody RichardsonRequest request) {
        Derivada result = extrapolacionRichardsonCase.calcularRichardson(
                request.expresion(), request.x(), request.h(), request.niveles());
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @PostMapping("/paso-complejo")
    @Operation(summary = "Calcular derivada por paso complejo (tecnica avanzada)",
            description = "Evalua Im(f(x + i*h)) / h en aritmetica compleja, eliminando el error de cancelacion sustractiva")
    public ResponseEntity<DerivadaResponse> pasoComplejo(@Valid @RequestBody PasoComplejoRequest request) {
        Derivada result = pasoComplejoCase.calcularPasoComplejo(
                request.expresion(), request.x(), request.h());
        return ResponseEntity.ok(mapper.toResponse(result));
    }

    @PostMapping("/comparar")
    @Operation(summary = "Comparar los 4 metodos de derivacion numerica sobre la misma funcion f(x)")
    public ResponseEntity<ComparacionDerivadasResponse> compararTodos(
            @Valid @RequestBody CompararDerivadasRequest request) {
        List<Derivada> resultados = compararMetodosCase.compararTodos(
                request.expresion(), request.x(), request.h());
        return ResponseEntity.ok(mapper.toComparacionResponse(request.expresion(), request.x(), resultados));
    }
}
