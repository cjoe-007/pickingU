package com.picku.web.dto;

public record OlaResponse(
        Long id,
        String codigo,
        String estado,
        String creadoEn,
        String cerradoEn,
        long totalPedidos) {
}
