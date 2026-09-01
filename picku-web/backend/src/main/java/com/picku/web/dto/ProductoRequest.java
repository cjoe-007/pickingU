package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

/** tipo: "PRODUCTO" | "EMPAQUE". Dimensiones y peso opcionales. */
public record ProductoRequest(
        @NotBlank String codigoBarras,
        @NotBlank String nombre,
        String tipo,
        Integer pesoGr,
        BigDecimal altoCm,
        BigDecimal anchoCm,
        BigDecimal largoCm,
        Boolean pickeable) {
}
