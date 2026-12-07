package com.herramientas.v1.Areas.application.port.out;

import com.herramientas.v1.Areas.domain.Areas;

/**
 * Interfaz de repositorio de areas que define los metodos para calcular las
 * areas
 * de las diferentes figuras geometricas
 * AreasRepositoryPort
 */
public interface AreasRepositoryPort {

    Areas AreaSquare(Double side);

    Areas AreaTriangule(Double base, Double heigth);

    Areas AreaCircle(Double radius);

    Areas AreaRectangle(Double base, Double height);
}
