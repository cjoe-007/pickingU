package com.picku.web.dto;

public record SedeResponse(
        Long id,
        Long empresaId,
        String nombre,
        boolean activo) {
}
