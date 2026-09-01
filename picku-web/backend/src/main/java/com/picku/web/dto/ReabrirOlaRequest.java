package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Reapertura de una ola por el ADMIN: re-confirma su contraseña y elige qué
 * pedidos (facturas) se vuelven a pickear.
 */
public record ReabrirOlaRequest(
        @NotBlank String password,
        @NotEmpty List<Long> pedidoIds) {
}
