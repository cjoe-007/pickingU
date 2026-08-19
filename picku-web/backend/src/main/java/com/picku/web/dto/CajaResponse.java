package com.picku.web.dto;

import java.math.BigDecimal;

public record CajaResponse(
        Long id,
        String nombre,
        BigDecimal largoCm,
        BigDecimal anchoCm,
        BigDecimal altoCm,
        BigDecimal volumenCm3,
        boolean activo) {
}
