package com.picku.web.dto;

import java.math.BigDecimal;

public record PendientePedidoResponse(
        Long id,
        String numeroFactura,
        String cliente,
        int items,
        BigDecimal unidades,
        String cajaNombre) {
}
