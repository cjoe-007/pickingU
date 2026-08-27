package com.picku.web.dto;

import java.util.List;

public record OlaDetailResponse(
        Long id,
        String codigo,
        String estado,
        List<PedidoResponse> pedidos) {
}
