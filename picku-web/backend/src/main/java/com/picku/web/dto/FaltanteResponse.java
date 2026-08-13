package com.picku.web.dto;

import java.math.BigDecimal;

public record FaltanteResponse(
        String numeroOrden,
        String sku,
        String descripcion,
        BigDecimal cantidadSolicitada,
        BigDecimal cantidadPickeada) {
}
