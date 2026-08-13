package com.picku.web.dto;

import java.math.BigDecimal;
import java.util.List;

/** Un producto a sacar en la línea, con su reparto por orden (líneas espejo). */
public record PickingItemResponse(
        Long productoId,
        String sku,
        String codigoBarras,
        String descripcion,
        BigDecimal cantidadTotal,
        BigDecimal cantidadPendiente,
        List<PickingOrdenResponse> ordenes) {
}
