package com.picku.web.dto;

public record MatriculaResponse(
        Long id,
        Long posicionId,
        Integer numeroPosicion,
        Long productoId,
        String productoNombre,
        String productoCodigoBarras) {
}
