package com.picku.service;

import com.picku.domain.Pedido;
import com.picku.domain.Producto;
import com.picku.repository.PedidoRepository;
import com.picku.web.dto.PedidoDetailResponse;
import com.picku.web.dto.PedidoDetalleResponse;
import com.picku.web.dto.PedidoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(Long empresaId) {
        return pedidoRepository.findByEmpresaIdOrderByCreadoEnDesc(empresaId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PedidoDetailResponse obtener(Long empresaId, Long id) {
        Pedido p = pedidoRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        List<PedidoDetalleResponse> detalles = p.getDetalles().stream().map(d -> {
            Producto prod = d.getProducto();
            BigDecimal volUnit = prod.getVolumenCm3();
            BigDecimal subtotal = volUnit != null ? volUnit.multiply(d.getCantidad()) : null;
            return new PedidoDetalleResponse(prod.getId(), prod.getCodigoBarras(), prod.getNombre(),
                    d.getCantidad(), volUnit, subtotal, d.getEstadoProducto().getCodigo());
        }).toList();
        return new PedidoDetailResponse(p.getId(), p.getNumeroFactura(), p.getCliente(), p.getEstado(),
                p.getVolumenTotalCm3(),
                p.getCaja() != null ? p.getCaja().getId() : null,
                p.getCaja() != null ? p.getCaja().getNombre() : null,
                detalles);
    }

    @Transactional
    public void eliminar(Long empresaId, Long id) {
        Pedido p = pedidoRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        pedidoRepository.delete(p);
    }

    private PedidoResponse toResponse(Pedido p) {
        return new PedidoResponse(p.getId(), p.getNumeroFactura(), p.getCliente(), p.getEstado(),
                p.getDetalles().size(), p.getVolumenTotalCm3(),
                p.getCaja() != null ? p.getCaja().getId() : null,
                p.getCaja() != null ? p.getCaja().getNombre() : null);
    }
}
