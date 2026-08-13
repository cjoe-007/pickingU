package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** estado opcional: FALTANTE fuerza faltante; si no, se deriva por cantidad. */
public record PickRequest(
        @NotNull Long pedidoDetalleId,
        @NotNull BigDecimal cantidad,
        BigDecimal pesoFisicoGr,
        String estado) {
}
