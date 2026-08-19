package com.picku.web.dto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String codigoBarras,
        String nombre,
        BigDecimal pesoGr,
        BigDecimal altoCm,
        BigDecimal anchoCm,
        BigDecimal largoCm,
        BigDecimal volumenCm3,
        boolean activo) {
}
