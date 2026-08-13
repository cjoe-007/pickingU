package com.picku.web;

import com.picku.domain.Pedido;
import com.picku.repository.PedidoRepository;
import com.picku.service.CapacidadService;
import com.picku.web.dto.GavetaProductoResponse;
import com.picku.web.dto.PedidoResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final CapacidadService capacidadService;

    public PedidoController(PedidoRepository pedidoRepository, CapacidadService capacidadService) {
        this.pedidoRepository = pedidoRepository;
        this.capacidadService = capacidadService;
    }

    /** Gavetas necesarias por producto (aviso de capacidad al matricular). */
    @GetMapping("/{id}/gavetas")
    public List<GavetaProductoResponse> gavetas(@PathVariable Long id) {
        return capacidadService.gavetasDeOrden(id);
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(@RequestParam(required = false) Boolean sinOla,
                                       @RequestParam(required = false) Long olaId) {
        List<Pedido> pedidos;
        if (Boolean.TRUE.equals(sinOla)) {
            pedidos = pedidoRepository.findByOlaIsNull();
        } else if (olaId != null) {
            pedidos = pedidoRepository.findByOlaId(olaId);
        } else {
            pedidos = pedidoRepository.findAll();
        }
        return pedidos.stream().map(this::toResponse).toList();
    }

    private PedidoResponse toResponse(Pedido p) {
        String cliente = p.getCliente() != null ? p.getCliente().getRazonSocial() : null;
        Long olaId = p.getOla() != null ? p.getOla().getId() : null;
        String olaCodigo = p.getOla() != null ? p.getOla().getCodigo() : null;
        return new PedidoResponse(p.getId(), p.getNumeroOrden(), cliente,
                p.getEstado(), p.getDetalles().size(), olaId, olaCodigo);
    }
}
