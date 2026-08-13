package com.picku.web.dto;

public record PedidoResponse(
        Long id,
        String numeroOrden,
        String cliente,
        String estado,
        int items,
        Long olaId,
        String olaCodigo) {
}
