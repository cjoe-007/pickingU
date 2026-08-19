package com.picku.web.dto;

import java.util.List;

public record UsuarioResponse(
        Long id,
        String username,
        String nombreCompleto,
        boolean activo,
        String temaPref,
        Long empresaId,
        String empresaNombre,
        List<String> perfiles) {
}
