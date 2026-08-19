package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PickRequest(
        @NotNull Long pedidoDetalleId,
        @NotBlank String codigoBarras) {
}
