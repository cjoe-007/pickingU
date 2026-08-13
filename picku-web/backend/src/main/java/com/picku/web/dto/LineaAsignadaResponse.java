package com.picku.web.dto;

public record LineaAsignadaResponse(
        Long id,
        int numero,
        String tipo,
        Long olaId,
        String olaCodigo,
        String estado,
        int totalOrdenes) {
}
