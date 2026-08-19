package com.picku.web.dto;

import java.util.List;

public record OlaDetailResponse(
        Long id,
        String codigo,
        String estado,
        int margenDesequilibrio,
        List<CargaPickeador> cargas,
        List<AsignacionResponse> asignaciones) {
}
