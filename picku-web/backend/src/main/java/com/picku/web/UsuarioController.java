package com.picku.web;

import com.picku.repository.UsuarioRepository;
import com.picku.service.UsuarioService;
import com.picku.web.dto.UsuarioCreateRequest;
import com.picku.web.dto.UsuarioResponse;
import com.picku.web.dto.UsuarioUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioService usuarioService, UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) String perfil, Authentication auth) {
        return usuarioService.listar(empresaActual(auth), perfil);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioCreateRequest req, Authentication auth) {
        return usuarioService.crear(empresaActual(auth), req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody UsuarioUpdateRequest req,
                                      Authentication auth) {
        return usuarioService.actualizar(empresaActual(auth), id, req);
    }

    @PostMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMIN')")
    public void activar(@PathVariable Long id, Authentication auth) {
        usuarioService.cambiarActivo(empresaActual(auth), id, true);
    }

    @PostMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMIN')")
    public void desactivar(@PathVariable Long id, Authentication auth) {
        usuarioService.cambiarActivo(empresaActual(auth), id, false);
    }

    private Long empresaActual(Authentication auth) {
        return usuarioRepository.findByUsername(auth.getName()).orElseThrow()
                .getEmpresa().getId();
    }
}
