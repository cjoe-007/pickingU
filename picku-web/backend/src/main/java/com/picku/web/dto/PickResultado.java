package com.picku.web.dto;

import java.math.BigDecimal;

public record PickResultado(
        Long pedidoDetalleId,
        BigDecimal cantidadPickeada,
        String estado,
        String resultadoPeso) {
}
