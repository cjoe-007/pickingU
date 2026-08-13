package com.picku.web.dto;

import java.math.BigDecimal;

public record PickingOrdenResponse(
        Long pedidoDetalleId,
        String numeroOrden,
        int numeroPosicion,
        BigDecimal cantidadSolicitada,
        BigDecimal cantidadPickeada,
        String estado) {
}
