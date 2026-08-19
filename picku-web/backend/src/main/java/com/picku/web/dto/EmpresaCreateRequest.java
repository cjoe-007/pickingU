package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

public record EmpresaCreateRequest(
        @NotBlank String nombre) {
}
