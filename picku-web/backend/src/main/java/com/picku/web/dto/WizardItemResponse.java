package com.picku.web.dto;

import java.math.BigDecimal;

public record WizardItemResponse(
        Long pedidoDetalleId,
        String codigoBarras,
        String nombre,
        BigDecimal cantidad,
        BigDecimal cantidadPickeada,
        String estado,
        Integer lineaNumero,
        Integer posicionNumero) {
}
