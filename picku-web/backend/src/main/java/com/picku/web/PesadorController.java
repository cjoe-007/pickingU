package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.service.PesadorService;
import com.picku.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pesador")
@PreAuthorize("hasAnyRole('ADMIN','PESADOR')")
public class PesadorController {

    private final PesadorService pesadorService;
    private final UsuarioRepository usuarioRepository;

    public PesadorController(PesadorService pesadorService, UsuarioRepository usuarioRepository) {
        this.pesadorService = pesadorService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/lineas")
    public List<LineaAsignadaResponse> lineasAsignadas(Authentication auth) {
        return pesadorService.lineasAsignadas(usuario(auth));
    }

    @GetMapping("/lineas/{id}/picking")
    public List<PickingItemResponse> pickingList(@PathVariable Long id, Authentication auth) {
        return pesadorService.pickingList(id, usuario(auth));
    }

    @PostMapping("/pick")
    public PickResultado pick(@Valid @RequestBody PickRequest req, Authentication auth) {
        return pesadorService.registrarPick(req, usuario(auth));
    }

    private Usuario usuario(Authentication auth) {
        return usuarioRepository.findByUsername(auth.getName()).orElseThrow();
    }
}
