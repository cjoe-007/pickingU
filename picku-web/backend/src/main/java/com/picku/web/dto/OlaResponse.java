package com.picku.web.dto;

public record OlaResponse(
        Long id,
        String codigo,
        String estado,
        int margenDesequilibrio,
        int totalPickeadores,
        int totalAsignados) {
}
