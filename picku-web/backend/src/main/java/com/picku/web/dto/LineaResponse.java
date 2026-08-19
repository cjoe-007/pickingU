package com.picku.web.dto;

public record LineaResponse(
        Long id,
        int numero,
        boolean activo,
        int totalPosiciones) {
}
