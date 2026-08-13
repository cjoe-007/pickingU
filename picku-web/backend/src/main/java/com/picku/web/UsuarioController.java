package com.picku.web;

import com.picku.domain.Perfil;
import com.picku.domain.Usuario;
import com.picku.repository.PerfilRepository;
import com.picku.repository.UsuarioRepository;
import com.picku.web.dto.UsuarioCreateRequest;
import com.picku.web.dto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             PerfilRepository perfilRepository,
                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(@RequestParam(required = false) String perfil) {
        return usuarioRepository.findAll().stream()
                .filter(u -> perfil == null
                        || u.getPerfiles().stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(perfil)))
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UsuarioResponse crear(@Valid @RequestBody UsuarioCreateRequest req) {
        if (usuarioRepository.existsByUsername(req.username())) {
            throw new IllegalArgumentException("El usuario '" + req.username() + "' ya existe.");
        }
        Usuario u = new Usuario();
        u.setUsername(req.username());
        u.setNombreCompleto(req.nombreCompleto());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        for (String codigo : req.perfiles()) {
            Perfil p = perfilRepository.findByCodigo(codigo.toUpperCase())
                    .orElseThrow(() -> new IllegalArgumentException("Perfil inexistente: " + codigo));
            u.getPerfiles().add(p);
        }
        usuarioRepository.save(u);
        return toResponse(u);
    }

    private UsuarioResponse toResponse(Usuario u) {
        var perfiles = u.getPerfiles().stream().map(Perfil::getCodigo).sorted().toList();
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombreCompleto(), u.getTemaPref(), perfiles);
    }
}
