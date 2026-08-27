package com.picku.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Cantidad objetivo (p. ej. "¿cuántas líneas?" o "¿cuántas posiciones?"). */
public record CantidadRequest(
        @NotNull @Min(0) Integer cantidad) {
}
