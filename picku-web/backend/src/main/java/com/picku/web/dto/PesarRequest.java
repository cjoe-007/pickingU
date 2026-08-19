package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PesarRequest(
        @NotNull Long pedidoId,
        @NotNull BigDecimal pesoRealGr) {
}
