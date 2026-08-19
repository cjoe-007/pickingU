package com.picku.web.dto;

import java.util.List;

public record IncompletoResponse(
        Long pedidoId,
        String numeroFactura,
        String cliente,
        String pickeadorNombre,
        List<IncompletoFaltanteItem> faltantes) {
}
