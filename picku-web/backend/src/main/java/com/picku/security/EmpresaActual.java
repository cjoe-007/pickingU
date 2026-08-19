package com.picku.security;

import com.picku.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Resuelve la empresa del usuario autenticado (aislamiento multiempresa). */
@Component
public class EmpresaActual {

    private final UsuarioRepository usuarioRepository;

    public EmpresaActual(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Long id(Authentication auth) {
        return usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."))
                .getEmpresa().getId();
    }
}
