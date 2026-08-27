package com.picku.service;

import com.picku.domain.Empresa;
import com.picku.domain.Perfil;
import com.picku.domain.Usuario;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.PerfilRepository;
import com.picku.repository.UsuarioRepository;
import com.picku.web.dto.UsuarioCreateRequest;
import com.picku.web.dto.UsuarioResponse;
import com.picku.web.dto.UsuarioUpdateRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD de usuarios acotado a la empresa del solicitante (multiempresa). */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          EmpresaRepository empresaRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Long empresaId, String perfilCodigo) {
        return usuarioRepository.findByEmpresaIdOrderByNombreCompleto(empresaId).stream()
                .filter(u -> perfilCodigo == null
                        || u.getPerfiles().stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(perfilCodigo)))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UsuarioResponse crear(Long empresaId, UsuarioCreateRequest req) {
        if (usuarioRepository.existsByUsername(req.username())) {
            throw new IllegalArgumentException("El usuario '" + req.username() + "' ya existe.");
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new IllegalStateException("Empresa no encontrada."));
        Usuario u = new Usuario();
        u.setEmpresa(empresa);
        u.setUsername(req.username());
        u.setNombreCompleto(req.nombreCompleto());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        aplicarPerfiles(u, req.perfiles());
        usuarioRepository.save(u);
        return toResponse(u);
    }

    @Transactional
    public UsuarioResponse actualizar(Long empresaId, Long id, UsuarioUpdateRequest req) {
        Usuario u = usuarioRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        u.setNombreCompleto(req.nombreCompleto());
        u.setActivo(req.activo());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        u.getPerfiles().clear();
        aplicarPerfiles(u, req.perfiles());
        usuarioRepository.save(u);
        return toResponse(u);
    }

    @Transactional
    public void cambiarActivo(Long empresaId, Long id, boolean activo) {
        Usuario u = usuarioRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        u.setActivo(activo);
        usuarioRepository.save(u);
    }

    public UsuarioResponse toResponse(Usuario u) {
        var perfiles = u.getPerfiles().stream().map(Perfil::getCodigo).sorted().toList();
        Empresa empresa = u.getEmpresa();   // nulo para SUPER_ADMIN
        return new UsuarioResponse(
                u.getId(), u.getUsername(), u.getNombreCompleto(), u.isActivo(), u.getTemaPref(),
                empresa == null ? null : empresa.getId(),
                empresa == null ? null : empresa.getNombre(),
                perfiles);
    }

    private void aplicarPerfiles(Usuario u, List<String> codigos) {
        for (String c : codigos) {
            String codigo = c.toUpperCase();
            if ("SUPER_ADMIN".equals(codigo)) {
                throw new IllegalArgumentException("No se puede asignar el perfil SUPER_ADMIN.");
            }
            Perfil p = perfilRepository.findByCodigo(codigo)
                    .orElseThrow(() -> new IllegalArgumentException("Perfil inexistente: " + c));
            u.getPerfiles().add(p);
        }
    }
}
