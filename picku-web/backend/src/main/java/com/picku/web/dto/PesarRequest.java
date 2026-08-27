package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PesarRequest(
        @NotNull Long pedidoId,
        @NotNull @PositiveOrZero Integer pesoRealGr) {
}
