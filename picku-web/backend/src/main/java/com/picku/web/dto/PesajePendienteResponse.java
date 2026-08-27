package com.picku.web.dto;

public record PesajePendienteResponse(
        Long pedidoId,
        String numeroFactura,
        String cliente,
        String estado,
        String cajaNombre,
        Integer pesoCajaGr,
        int pesoEsperadoGr) {
}
