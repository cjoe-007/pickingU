package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

/** Marca faltante una línea del pedido (cantidadEncontrada opcional). */
public record FaltanteRequest(
        @NotNull Long pedidoDetalleId,
        Integer cantidadEncontrada) {
}
