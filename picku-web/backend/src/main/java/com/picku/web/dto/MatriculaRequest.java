package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(
        @NotNull Long posicionId,
        @NotNull Long productoId) {
}
