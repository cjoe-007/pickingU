package com.picku.web.dto;

import java.math.BigDecimal;

public record CargaPickeador(
        Long pickeadorId,
        String nombre,
        int pedidos,
        BigDecimal unidades) {
}
