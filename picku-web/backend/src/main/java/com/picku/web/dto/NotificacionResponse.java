package com.picku.web.dto;

public record NotificacionResponse(
        Long id,
        String tipo,
        String titulo,
        String mensaje,
        Long referenciaId,
        boolean leida,
        String creadoEn) {
}
