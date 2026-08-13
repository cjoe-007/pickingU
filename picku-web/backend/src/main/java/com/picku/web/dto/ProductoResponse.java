package com.picku.web.dto;

public record ProductoResponse(
        Long id,
        String sku,
        String codigoBarras,
        String descripcion,
        String unidadMedida) {
}
