package com.picku.web.dto;

import java.util.List;

public record OlaResponse(
        Long id,
        String codigo,
        String metodo,
        String estado,
        List<LineaResponse> lineas) {
}
