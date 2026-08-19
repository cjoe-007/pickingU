package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** cantidadEncontrada opcional (default 0). */
public record FaltanteRequest(
        @NotNull Long pedidoDetalleId,
        BigDecimal cantidadEncontrada) {
}
