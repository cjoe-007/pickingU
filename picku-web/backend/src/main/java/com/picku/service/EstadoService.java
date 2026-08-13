package com.picku.service;

import com.picku.domain.Ola;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.repository.OlaRepository;
import com.picku.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Deriva el estado del pedido (y de la ola) a partir de los estados por producto. */
@Service
public class EstadoService {

    private final PedidoRepository pedidoRepository;
    private final OlaRepository olaRepository;

    public EstadoService(PedidoRepository pedidoRepository, OlaRepository olaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.olaRepository = olaRepository;
    }

    @Transactional
    public void recalcularPedido(Long pedidoId) {
        Pedido p = pedidoRepository.findById(pedidoId).orElse(null);
        if (p == null || p.getDetalles().isEmpty()) {
            return;
        }
        int total = p.getDetalles().size();
        int pickeados = 0, finales = 0, anulados = 0, conAvance = 0;
        for (PedidoDetalle d : p.getDetalles()) {
            String cod = d.getEstadoProducto().getCodigo();
            if (d.getEstadoProducto().isEsFinal()) finales++;
            if ("PICKEADO".equals(cod)) pickeados++;
            if ("ANULADO".equals(cod)) anulados++;
            if (d.getCantidadPickeada().compareTo(BigDecimal.ZERO) > 0 || d.getEstadoProducto().isEsFinal()) conAvance++;
        }

        String nuevo;
        if (anulados == total) {
            nuevo = "ANULADO";
        } else if (pickeados == total) {
            nuevo = "COMPLETADO";
        } else if (finales == total) {
            nuevo = "PARCIAL";
        } else if (conAvance > 0) {
            nuevo = "EN_PROCESO";
        } else {
            nuevo = "PENDIENTE";
        }
        p.setEstado(nuevo);
        pedidoRepository.save(p);

        if (p.getOla() != null) {
            recalcularOla(p.getOla().getId());
        }
    }

    @Transactional
    public void recalcularOla(Long olaId) {
        Ola ola = olaRepository.findById(olaId).orElse(null);
        if (ola == null || "CERRADA".equals(ola.getEstado()) || "ANULADA".equals(ola.getEstado())) {
            return;
        }
        List<Pedido> pedidos = pedidoRepository.findByOlaId(olaId);
        if (pedidos.isEmpty()) {
            return;
        }
        boolean todosCerrados = pedidos.stream()
                .allMatch(p -> List.of("COMPLETADO", "PARCIAL", "ANULADO").contains(p.getEstado()));
        ola.setEstado(todosCerrados ? "COMPLETADA" : "EN_PROCESO");
        olaRepository.save(ola);
    }
}
