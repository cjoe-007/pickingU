package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

/** Escaneo de factura sobre una línea ya escaneada. */
public record FacturaScanRequest(
        @NotBlank String lineaCodigo,
        @NotBlank String numeroFactura) {
}
