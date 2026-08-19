package com.picku.web.dto;

import java.math.BigDecimal;

public record PesajePendienteResponse(
        Long pedidoId,
        String numeroFactura,
        String cliente,
        String estado,
        String cajaNombre,
        BigDecimal pesoEsperadoGr) {
}
