package com.picku.web;

import com.picku.security.SedeActual;
import com.picku.service.PedidoService;
import com.picku.web.dto.PedidoDetailResponse;
import com.picku.web.dto.PedidoResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Pedidos (facturas) de la sede actual. */
@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasAnyRole('ADMIN','PESADOR')")
public class PedidoController {

    private final PedidoService pedidoService;
    private final SedeActual sedeActual;

    public PedidoController(PedidoService pedidoService, SedeActual sedeActual) {
        this.pedidoService = pedidoService;
        this.sedeActual = sedeActual;
    }

    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) Long olaId,
                                       Authentication auth, HttpServletRequest request) {
        return pedidoService.listar(sedeActual.idRequerida(auth, request), olaId);
    }

    @GetMapping("/{id}")
    public PedidoDetailResponse detalle(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        return pedidoService.detalle(sedeActual.idRequerida(auth, request), id);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        pedidoService.eliminar(sedeActual.idRequerida(auth, request), id);
    }

    @GetMapping("/{id}/picking-list")
    public ResponseEntity<byte[]> pickingList(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        byte[] pdf = pedidoService.pickingListPdf(sedeActual.idRequerida(auth, request), id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"picking-" + id + ".pdf\"")
                .body(pdf);
    }
}
