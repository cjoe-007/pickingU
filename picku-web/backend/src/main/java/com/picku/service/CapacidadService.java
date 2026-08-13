package com.picku.service;

import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.Producto;
import com.picku.repository.PedidoRepository;
import com.picku.web.dto.GavetaProductoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Capacidad física de gaveta: cuántas gavetas necesita cada producto de la orden.
 * Sirve de aviso al matricular (ej. "no entran 40 perfumes en una gaveta").
 */
@Service
public class CapacidadService {

    private final PedidoRepository pedidoRepository;

    public CapacidadService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<GavetaProductoResponse> gavetasDeOrden(Long pedidoId) {
        Pedido p = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        return p.getDetalles().stream().map(d -> {
            Producto prod = d.getProducto();
            Integer upg = prod.getUnidadesPorGaveta();
            Integer gavetas = null;
            if (upg != null && upg > 0) {
                gavetas = d.getCantidadSolicitada()
                        .divide(BigDecimal.valueOf(upg), 0, RoundingMode.CEILING)
                        .intValue();
            }
            return new GavetaProductoResponse(
                    prod.getId(), prod.getSku(), prod.getDescripcion(),
                    d.getCantidadSolicitada(), upg, gavetas);
        }).toList();
    }
}
