package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

/** Deshace el pickeo de una línea del pedido (vuelve a PENDIENTE). */
public record DeshacerRequest(
        @NotNull Long pedidoDetalleId) {
}
