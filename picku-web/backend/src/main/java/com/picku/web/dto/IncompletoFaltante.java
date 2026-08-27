package com.picku.web.dto;

public record IncompletoFaltante(
        String codigoBarras,
        String nombre,
        int cantidadSolicitada,
        int cantidadPickeada,
        int cantidadFaltante) {
}
