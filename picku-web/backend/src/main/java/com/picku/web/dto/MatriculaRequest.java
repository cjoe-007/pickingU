package com.picku.web.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Matricula (asigna) órdenes a posiciones de una estación (línea de sacado). */
public record MatriculaRequest(
        @NotNull Long lineaSacadoId,
        @NotEmpty List<Asignacion> asignaciones) {

    public record Asignacion(
            @NotNull Integer numeroPosicion,
            @NotNull Long pedidoId) {
    }
}
