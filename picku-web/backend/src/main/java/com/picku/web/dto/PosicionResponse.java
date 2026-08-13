package com.picku.web.dto;

public record PosicionResponse(
        int numeroPosicion,
        Long pedidoId,
        String numeroOrden) {
}
