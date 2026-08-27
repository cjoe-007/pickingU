package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Confirma un producto escaneando su código dentro del pedido. */
public record PickRequest(
        @NotNull Long pedidoId,
        @NotBlank String codigoBarras) {
}
