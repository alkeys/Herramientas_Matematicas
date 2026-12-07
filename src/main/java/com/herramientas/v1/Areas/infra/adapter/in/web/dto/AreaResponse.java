package com.herramientas.v1.Areas.infra.adapter.in.web.dto;

import com.herramientas.v1.Areas.domain.Areas;

public record AreaResponse(
        Double area_m2,
        String nombre) {

    public static AreaResponse fromDomain(Areas area) {
        return new AreaResponse(area.area_m2(), area.nombre());
    }
}
