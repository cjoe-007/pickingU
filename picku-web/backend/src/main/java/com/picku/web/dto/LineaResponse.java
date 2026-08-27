package com.picku.web.dto;

public record LineaResponse(
        Long id,
        Integer numero,
        String tipo,          // BASE | ESPEJO
        boolean esBase,
        Long lineaBaseId,
        String codigoBarras,
        boolean activo,
        long totalPosiciones) {
}
