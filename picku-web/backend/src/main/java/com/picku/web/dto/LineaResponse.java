package com.picku.web.dto;

import java.util.List;

public record LineaResponse(
        Long id,
        int numero,
        String tipo,
        Long lineaOrigenId,
        String estado,
        List<PosicionResponse> posiciones) {
}
