package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CajaRequest(
        @NotBlank String nombre,
        @NotNull BigDecimal largoCm,
        @NotNull BigDecimal anchoCm,
        @NotNull BigDecimal altoCm) {
}
