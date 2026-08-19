package com.picku.web.dto;

import java.math.BigDecimal;

public record PedidoResponse(
        Long id,
        String numeroFactura,
        String cliente,
        String estado,
        int items,
        BigDecimal volumenTotalCm3,
        Long cajaId,
        String cajaNombre) {
}
