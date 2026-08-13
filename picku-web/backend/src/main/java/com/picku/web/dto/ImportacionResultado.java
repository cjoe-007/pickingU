package com.picku.web.dto;

import java.util.List;

public record ImportacionResultado(
        Long importacionId,
        int totalRegistros,
        int totalOk,
        int totalError,
        String estado,
        List<String> errores) {
}
