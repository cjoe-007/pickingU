package com.picku.web.dto;

import java.math.BigDecimal;

public record AsignacionResponse(
        Long id,
        Long pedidoId,
        String numeroFactura,
        String cliente,
        BigDecimal unidades,
        Long pickeadorId,
        String pickeadorNombre) {
}
