package com.picku.web;

import com.picku.repository.UsuarioRepository;
import com.picku.service.PickeadorService;
import com.picku.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pickeador")
@PreAuthorize("hasAnyRole('ADMIN','PICKEADOR')")
public class PickeadorController {

    private final PickeadorService pickeadorService;
    private final UsuarioRepository usuarioRepository;

    public PickeadorController(PickeadorService pickeadorService, UsuarioRepository usuarioRepository) {
        this.pickeadorService = pickeadorService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/pedidos")
    public List<PickeadorPedidoResponse> misPedidos(Authentication auth) {
        return pickeadorService.misPedidos(actorId(auth));
    }

    @GetMapping("/pedidos/{pedidoId}/items")
    public List<WizardItemResponse> items(@PathVariable Long pedidoId, Authentication auth) {
        return pickeadorService.items(actorId(auth), pedidoId);
    }

    @PostMapping("/pick")
    public PickResultado pick(@Valid @RequestBody PickRequest req, Authentication auth) {
        return pickeadorService.pick(actorId(auth), req.pedidoDetalleId(), req.codigoBarras());
    }

    @PostMapping("/faltante")
    public PickResultado faltante(@Valid @RequestBody FaltanteRequest req, Authentication auth) {
        return pickeadorService.faltante(actorId(auth), req.pedidoDetalleId(), req.cantidadEncontrada());
    }

    private Long actorId(Authentication auth) {
        return usuarioRepository.findByUsername(auth.getName()).orElseThrow().getId();
    }
}
