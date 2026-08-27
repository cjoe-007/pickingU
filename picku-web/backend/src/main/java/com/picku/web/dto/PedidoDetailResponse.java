package com.picku.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record PedidoDetailResponse(
        Long id,
        String numeroFactura,
        String cliente,
        String estado,
        String olaCodigo,
        BigDecimal volumenTotalCm3,
        Long cajaId,
        String cajaNombre,
        List<PedidoDetalleResponse> detalles) {
}
