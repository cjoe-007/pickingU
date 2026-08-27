package com.picku.service;

import com.picku.domain.Empresa;
import com.picku.domain.Perfil;
import com.picku.domain.Sede;
import com.picku.domain.Usuario;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.PerfilRepository;
import com.picku.repository.SedeRepository;
import com.picku.repository.UsuarioRepository;
import com.picku.web.dto.EmpresaCreateRequest;
import com.picku.web.dto.EmpresaResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Gestión de empresas por el SUPER_ADMIN: alta de empresa + su usuario ADMIN. */
@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final SedeRepository sedeRepository;
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public EmpresaService(EmpresaRepository empresaRepository,
                          SedeRepository sedeRepository,
                          UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.empresaRepository = empresaRepository;
        this.sedeRepository = sedeRepository;
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponse> listar() {
        return empresaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public EmpresaResponse crear(EmpresaCreateRequest req) {
        if (empresaRepository.existsByNombreIgnoreCase(req.nombre())) {
            throw new IllegalArgumentException("Ya existe una empresa con ese nombre.");
        }
        if (usuarioRepository.existsByUsername(req.adminUsername())) {
            throw new IllegalArgumentException("El usuario '" + req.adminUsername() + "' ya existe.");
        }
        Perfil admin = perfilRepository.findByCodigo("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Falta el perfil ADMIN."));

        Empresa empresa = new Empresa();
        empresa.setNombre(req.nombre());
        empresaRepository.save(empresa);

        Usuario u = new Usuario();
        u.setEmpresa(empresa);
        u.setUsername(req.adminUsername());
        u.setNombreCompleto(req.adminNombre());
        u.setPasswordHash(passwordEncoder.encode(req.adminPassword()));
        u.getPerfiles().add(admin);
        usuarioRepository.save(u);

        if (req.sedeInicial() != null && !req.sedeInicial().isBlank()) {
            Sede sede = new Sede();
            sede.setEmpresa(empresa);
            sede.setNombre(req.sedeInicial().trim());
            sedeRepository.save(sede);
        }
        return toResponse(empresa);
    }

    @Transactional
    public EmpresaResponse cambiarActivo(Long id, boolean activo) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Empresa no encontrada."));
        empresa.setActivo(activo);
        empresaRepository.save(empresa);
        return toResponse(empresa);
    }

    private EmpresaResponse toResponse(Empresa e) {
        return new EmpresaResponse(e.getId(), e.getNombre(), e.isActivo(),
                sedeRepository.countByEmpresaId(e.getId()));
    }
}
