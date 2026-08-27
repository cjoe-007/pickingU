package com.picku.web.dto;

/** Resultado de escanear una línea: desbloquea y ubica empresa/sede/línea. */
public record LineaScanResponse(
        Long lineaId,
        Integer numero,
        String tipo,
        String codigoBarras,
        Long sedeId,
        String sedeNombre,
        String empresaNombre) {
}
