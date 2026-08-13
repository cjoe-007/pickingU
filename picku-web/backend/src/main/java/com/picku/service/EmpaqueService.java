package com.picku.service;

import com.picku.domain.Pedido;
import com.picku.domain.Usuario;
import com.picku.repository.PedidoRepository;
import com.picku.web.dto.EmpaqueCerrarRequest;
import com.picku.web.dto.EmpaquePedidoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class EmpaqueService {

    private final PedidoRepository pedidoRepository;

    public EmpaqueService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    /** Órdenes listas para empacar: completadas o parciales, aún sin empacar. */
    @Transactional(readOnly = true)
    public List<EmpaquePedidoResponse> pendientes() {
        return pedidoRepository.findByEstadoInAndEmpacadoEnIsNull(List.of("COMPLETADO", "PARCIAL"))
                .stream()
                .map(p -> new EmpaquePedidoResponse(
                        p.getId(),
                        p.getNumeroOrden(),
                        p.getCliente() != null ? p.getCliente().getRazonSocial() : null,
                        p.getEstado(),
                        p.getDetalles().size()))
                .toList();
    }

    @Transactional
    public void cerrar(Long pedidoId, EmpaqueCerrarRequest req, Usuario empacador) {
        Pedido p = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        p.setPesoKg(req.pesoKg());
        p.setBultos(req.bultos());
        p.setEmpacador(empacador);
        p.setEmpacadoEn(OffsetDateTime.now());
        pedidoRepository.save(p);
    }
}
