package com.picku.web.dto;

public record AuditoriaResponse(
        Long id,
        String fecha,
        Long sedeId,
        Long lineaId,
        String usuario,
        String rol,
        String numeroFactura,
        String accion,
        String estadoAnterior,
        String estadoNuevo,
        String pickeador,
        String pesador,
        String faltantes,
        Integer peso,
        String resultado) {
}
