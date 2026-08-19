package com.picku.web.dto;

public record MatriculaResponse(
        Long id,
        Long posicionId,
        int numeroPosicion,
        Long lineaId,
        int lineaNumero,
        Long productoId,
        String productoNombre,
        String codigoBarras) {
}
