package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

public record SedeRequest(
        @NotBlank String nombre,
        boolean activo) {
}
