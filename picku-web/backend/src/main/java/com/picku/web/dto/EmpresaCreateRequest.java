package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Alta de empresa por el SUPER_ADMIN: crea la empresa y su usuario ADMIN.
 * Opcionalmente crea la primera sede (si {@code sedeInicial} viene informada).
 */
public record EmpresaCreateRequest(
        @NotBlank String nombre,
        @NotBlank String adminUsername,
        @NotBlank String adminPassword,
        @NotBlank String adminNombre,
        String sedeInicial) {
}
