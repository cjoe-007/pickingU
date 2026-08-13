package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.service.AsignacionService;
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
    private final AsignacionService asignacionService;
    private final UsuarioRepository usuarioRepository;

    public OlaController(OlaService olaService,
                         AsignacionService asignacionService,
                         UsuarioRepository usuarioRepository) {
        this.olaService = olaService;
        this.asignacionService = asignacionService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public OlaResponse crear(@Valid @RequestBody OlaCreateRequest req, Authentication auth) {
        Usuario u = usuarioRepository.findByUsername(auth.getName()).orElseThrow();
        return olaService.crear(req, u);
    }

    @GetMapping
    public List<OlaResponse> listar() {
        return olaService.listar();
    }

    @GetMapping("/{id}")
    public OlaResponse obtener(@PathVariable Long id) {
        return olaService.obtener(id);
    }

    @PostMapping("/{id}/pedidos")
    public OlaResponse asignarPedidos(@PathVariable Long id, @Valid @RequestBody AsignarPedidosRequest req) {
        olaService.asignarPedidos(id, req.pedidoIds());
        return olaService.obtener(id);
    }

    @PostMapping("/{id}/lineas")
    public LineaResponse crearLinea(@PathVariable Long id, @Valid @RequestBody LineaCreateRequest req) {
        return olaService.crearLinea(id, req);
    }

    @PostMapping("/{id}/matricula")
    public OlaResponse matricular(@PathVariable Long id, @Valid @RequestBody MatriculaRequest req) {
        olaService.matricular(id, req);
        return olaService.obtener(id);
    }

    @PostMapping("/{id}/liberar")
    public OlaResponse liberar(@PathVariable Long id) {
        olaService.liberar(id);
        return olaService.obtener(id);
    }

    /** Asigna un pesador a una línea de la ola y le envía una notificación. */
    @PostMapping("/{id}/lineas/{lineaId}/pesador")
    public OlaResponse asignarPesador(@PathVariable Long id,
                                      @PathVariable Long lineaId,
                                      @Valid @RequestBody AsignarPesadorRequest req) {
        asignacionService.asignarPesador(id, lineaId, req.pesadorId());
        return olaService.obtener(id);
    }
}
