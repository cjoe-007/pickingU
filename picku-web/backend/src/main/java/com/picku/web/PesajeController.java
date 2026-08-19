package com.picku.web;

import com.picku.repository.UsuarioRepository;
import com.picku.security.EmpresaActual;
import com.picku.service.PesajeService;
import com.picku.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pesaje")
@PreAuthorize("hasAnyRole('ADMIN','PESADOR')")
public class PesajeController {

    private final PesajeService pesajeService;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaActual empresaActual;

    public PesajeController(PesajeService pesajeService, UsuarioRepository usuarioRepository, EmpresaActual empresaActual) {
        this.pesajeService = pesajeService;
        this.usuarioRepository = usuarioRepository;
        this.empresaActual = empresaActual;
    }

    @GetMapping("/pendientes")
    public List<PesajePendienteResponse> pendientes(Authentication auth) {
        return pesajeService.pendientes(empresaActual.id(auth));
    }

    @GetMapping("/incompletos")
    public List<IncompletoResponse> incompletos(Authentication auth) {
        return pesajeService.incompletos(empresaActual.id(auth));
    }

    @PostMapping
    public PesajeResultado pesar(@Valid @RequestBody PesarRequest req, Authentication auth) {
        Long pesadorId = usuarioRepository.findByUsername(auth.getName()).orElseThrow().getId();
        return pesajeService.pesar(empresaActual.id(auth), pesadorId, req.pedidoId(), req.pesoRealGr());
    }
}
