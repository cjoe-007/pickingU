package com.picku.web.dto;

public record PesajeResultado(
        Long pedidoId,
        int pesoEsperadoGr,
        int pesoRealGr,
        int diferenciaGr,
        String resultado) {
}
