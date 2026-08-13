package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record UsuarioCreateRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String nombreCompleto,
        @NotEmpty List<String> perfiles) {
}
