package com.picku.web.dto;

public record PickResultado(
        Long pedidoDetalleId,
        String estadoProducto,
        String pedidoEstado) {
}
