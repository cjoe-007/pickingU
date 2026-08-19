package com.picku.web.dto;

import java.util.List;

public record ImportResultado(
        int importados,
        int actualizados,
        int errores,
        List<String> mensajes) {
}
