package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.service.EmpaqueService;
import com.picku.service.PackingListService;
import com.picku.web.dto.EmpaqueCerrarRequest;
import com.picku.web.dto.EmpaquePedidoResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empaque")
@PreAuthorize("hasAnyRole('ADMIN','EMPACADOR')")
public class EmpacadorController {

    private final EmpaqueService empaqueService;
    private final PackingListService packingListService;
    private final UsuarioRepository usuarioRepository;

    public EmpacadorController(EmpaqueService empaqueService,
                               PackingListService packingListService,
                               UsuarioRepository usuarioRepository) {
        this.empaqueService = empaqueService;
        this.packingListService = packingListService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/pendientes")
    public List<EmpaquePedidoResponse> pendientes() {
        return empaqueService.pendientes();
    }

    @PostMapping("/{pedidoId}/cerrar")
    public void cerrar(@PathVariable Long pedidoId,
                       @RequestBody EmpaqueCerrarRequest req,
                       Authentication auth) {
        Usuario u = usuarioRepository.findByUsername(auth.getName()).orElseThrow();
        empaqueService.cerrar(pedidoId, req, u);
    }

    @GetMapping("/{pedidoId}/packing-list.pdf")
    public ResponseEntity<byte[]> packingList(@PathVariable Long pedidoId) {
        byte[] pdf = packingListService.generar(pedidoId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=packing-" + pedidoId + ".pdf")
                .body(pdf);
    }
}
