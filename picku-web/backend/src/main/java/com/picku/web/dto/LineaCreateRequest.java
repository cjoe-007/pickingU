package com.picku.web.dto;

import jakarta.validation.constraints.NotNull;

/** tipo = BASE | ESPEJO. Si es ESPEJO, lineaOrigenId es obligatorio. */
public record LineaCreateRequest(
        @NotNull Integer numero,
        String tipo,
        Long lineaOrigenId) {
}
