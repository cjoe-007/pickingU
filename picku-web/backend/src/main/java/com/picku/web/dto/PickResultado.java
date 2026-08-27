package com.picku.web.dto;

public record PickResultado(
        Long pedidoDetalleId,
        String codigoBarras,
        int cantidad,
        int cantidadPickeada,
        String detalleEstado,
        String pedidoEstado) {
}
