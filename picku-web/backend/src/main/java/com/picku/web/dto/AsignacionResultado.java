package com.picku.web.dto;

import java.util.List;

/** alerta != null cuando el desequilibrio supera el margen; sugeridos = pickeadores con menos carga. */
public record AsignacionResultado(
        AsignacionResponse asignacion,
        String alerta,
        List<CargaPickeador> sugeridos,
        List<CargaPickeador> cargas) {
}
