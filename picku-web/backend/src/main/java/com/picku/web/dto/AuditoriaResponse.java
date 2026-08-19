package com.picku.web.dto;

import java.math.BigDecimal;

public record AuditoriaResponse(
        Long id,
        String fecha,
        String usuario,
        String rol,
        Long pedidoId,
        String accion,
        String estadoAnterior,
        String estadoNuevo,
        String faltantes,
        BigDecimal peso,
        String resultadoValidacion) {
}
