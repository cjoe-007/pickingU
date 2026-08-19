package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarRequest(
        @NotNull Long pedidoId,
        @NotNull Long pickeadorId) {
}
