package com.picku.web.dto;

public record EmpresaResponse(
        Long id,
        String nombre,
        boolean activo,
        long sedes) {
}
