package com.picku.web.dto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String codigoBarras,
        String nombre,
        String tipo,
        Integer pesoGr,
        BigDecimal altoCm,
        BigDecimal anchoCm,
        BigDecimal largoCm,
        BigDecimal volumenCm3,
        boolean activo,
        boolean pickeable) {
}
