package com.picku.web;

import com.picku.repository.UsuarioRepository;
import com.picku.security.EmpresaActual;
import com.picku.service.OlaService;
import com.picku.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/olas")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class OlaController {

    private final OlaService olaService;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaActual empresaActual;

    public OlaController(OlaService olaService, UsuarioRepository usuarioRepository, EmpresaActual empresaActual) {
        this.olaService = olaService;
        this.usuarioRepository = usuarioRepository;
        this.empresaActual = empresaActual;
    }

    @PostMapping
    public OlaResponse crear(@Valid @RequestBody OlaCreateRequest req, Authentication auth) {
        Long actorId = usuarioRepository.findByUsername(auth.getName()).orElseThrow().getId();
        return olaService.crear(empresaActual.id(auth), actorId, req);
    }

    @GetMapping
    public List<OlaResponse> listar(Authentication auth) {
        return olaService.listar(empresaActual.id(auth));
    }

    @GetMapping("/pendientes")
    public List<PendientePedidoResponse> pendientes(Authentication auth) {
        return olaService.pendientes(empresaActual.id(auth));
    }

    @GetMapping("/{id}")
    public OlaDetailResponse obtener(@PathVariable Long id, Authentication auth) {
        return olaService.obtener(empresaActual.id(auth), id);
    }

    @PutMapping("/{id}/pickeadores")
    public OlaDetailResponse setPickeadores(@PathVariable Long id,
                                            @RequestBody PickeadoresRequest req,
                                            Authentication auth) {
        return olaService.setPickeadores(empresaActual.id(auth), id, req.pickeadorIds());
    }

    @PostMapping("/{id}/asignar")
    public AsignacionResultado asignar(@PathVariable Long id,
                                       @Valid @RequestBody AsignarRequest req,
                                       Authentication auth) {
        Long actorId = usuarioRepository.findByUsername(auth.getName()).orElseThrow().getId();
        return olaService.asignarManual(empresaActual.id(auth), actorId, id, req.pedidoId(), req.pickeadorId());
    }

    @PostMapping("/{id}/asignar-automatico")
    public List<CargaPickeador> asignarAutomatico(@PathVariable Long id, Authentication auth) {
        Long actorId = usuarioRepository.findByUsername(auth.getName()).orElseThrow().getId();
        return olaService.asignarAutomatico(empresaActual.id(auth), actorId, id);
    }

    @DeleteMapping("/{id}/asignaciones/{asignacionId}")
    public void desasignar(@PathVariable Long id, @PathVariable Long asignacionId, Authentication auth) {
        olaService.desasignar(empresaActual.id(auth), asignacionId);
    }
}
