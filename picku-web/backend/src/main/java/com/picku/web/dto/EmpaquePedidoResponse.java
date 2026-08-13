package com.picku.web.dto;

public record EmpaquePedidoResponse(
        Long id,
        String numeroOrden,
        String cliente,
        String estado,
        int items) {
}
