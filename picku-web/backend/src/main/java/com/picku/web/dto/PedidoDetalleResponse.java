package com.picku.web.dto;

public record PedidoDetalleResponse(
        Long productoId,
        String codigoBarras,
        String nombre,
        int cantidad,
        int cantidadPickeada,
        String estado,
        Integer posicionNumero) {
}
