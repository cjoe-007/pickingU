package com.picku.web.dto;

import java.math.BigDecimal;

public record PedidoDetalleResponse(
        Long productoId,
        String codigoBarras,
        String nombre,
        BigDecimal cantidad,
        BigDecimal volumenUnitCm3,
        BigDecimal subtotalCm3,
        String estado) {
}
