package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** password opcional (si viene, se cambia). */
public record UsuarioUpdateRequest(
        @NotBlank String nombreCompleto,
        @NotEmpty List<String> perfiles,
        boolean activo,
        String password) {
}
