package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank String codigoBarras,
        @NotBlank String nombre,
        BigDecimal pesoGr,
        BigDecimal altoCm,
        BigDecimal anchoCm,
        BigDecimal largoCm) {
}
