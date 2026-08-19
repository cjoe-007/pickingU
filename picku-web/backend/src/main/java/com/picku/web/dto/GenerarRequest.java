package com.picku.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Genera del 1 hasta N (idempotente: no duplica los existentes). */
public record GenerarRequest(
        @NotNull @Min(1) Integer hasta) {
}
