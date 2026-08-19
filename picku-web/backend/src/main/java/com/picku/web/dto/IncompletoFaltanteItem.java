package com.picku.web.dto;

import java.math.BigDecimal;

public record IncompletoFaltanteItem(
        String codigoBarras,
        String nombre,
        BigDecimal cantidadSolicitada,
        BigDecimal cantidadEncontrada,
        BigDecimal cantidadFaltante) {
}
