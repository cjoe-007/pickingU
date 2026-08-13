package com.picku.web.dto;

import java.math.BigDecimal;

public record GavetaProductoResponse(
        Long productoId,
        String sku,
        String descripcion,
        BigDecimal cantidad,
        Integer unidadesPorGaveta,
        Integer gavetasNecesarias) {
}
