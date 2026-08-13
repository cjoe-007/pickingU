package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarPesadorRequest(
        @NotNull Long pesadorId) {
}
