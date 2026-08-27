package com.picku.security;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Resuelve el usuario autenticado y su empresa (aislamiento multiempresa).
 * El SUPER_ADMIN no pertenece a ninguna empresa: {@link #id} lanza 403 si se
 * usa en un endpoint acotado por empresa.
 */
@Component
public class EmpresaActual {

    private final UsuarioRepository usuarioRepository;

    public EmpresaActual(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario usuario(Authentication auth) {
        return usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));
    }

    /** Id de empresa del solicitante; 403 si es SUPER_ADMIN (sin empresa). */
    public Long id(Authentication auth) {
        Usuario u = usuario(auth);
        if (u.getEmpresa() == null) {
            throw new AccessDeniedException("El SUPER_ADMIN no opera dentro de una empresa.");
        }
        return u.getEmpresa().getId();
    }

    public boolean esSuperAdmin(Authentication auth) {
        return usuario(auth).getEmpresa() == null;
    }
}
