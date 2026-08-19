package com.picku.web.dto;

import java.math.BigDecimal;

public record PesajeResultado(
        Long pedidoId,
        BigDecimal pesoEsperadoGr,
        BigDecimal pesoRealGr,
        BigDecimal diferenciaGr,
        String resultado) {
}
