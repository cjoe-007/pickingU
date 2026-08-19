package com.picku.web.dto;

public record PickeadorPedidoResponse(
        Long pedidoId,
        String numeroFactura,
        String cliente,
        String estado,
        int items,
        int pendientes,
        String cajaNombre) {
}
