package com.picku.web.dto;

import java.util.List;

public record UsuarioResponse(
        Long id,
        String username,
        String nombreCompleto,
        String temaPref,
        List<String> perfiles) {
}
