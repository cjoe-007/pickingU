package com.picku.web.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UsuarioResponse usuario) {
}
