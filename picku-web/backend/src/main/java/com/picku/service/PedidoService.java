package com.picku.service;

import com.picku.domain.EstadoOla;
import com.picku.domain.EstadoPedido;
import com.picku.domain.Linea;
import com.picku.domain.Matricula;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.TipoLinea;
import com.picku.repository.LineaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.OlaRepository;
import com.picku.repository.PedidoRepository;
import com.picku.web.dto.PedidoDetailResponse;
import com.picku.web.dto.PedidoDetalleResponse;
import com.picku.web.dto.PedidoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Consulta de pedidos, detalle con posición y generación de la picking list. */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final OlaRepository olaRepository;
    private final LineaRepository lineaRepository;
    private final MatriculaRepository matriculaRepository;
    private final PickingListPdfService pdfService;

    public PedidoService(PedidoRepository pedidoRepository,
                         OlaRepository olaRepository,
                         LineaRepository lineaRepository,
                         MatriculaRepository matriculaRepository,
                         PickingListPdfService pdfService) {
        this.pedidoRepository = pedidoRepository;
        this.olaRepository = olaRepository;
        this.lineaRepository = lineaRepository;
        this.matriculaRepository = matriculaRepository;
        this.pdfService = pdfService;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(Long sedeId, Long olaId) {
        List<Pedido> pedidos = (olaId != null)
                ? pedidoRepository.findByOlaIdOrderByNumeroFactura(olaId).stream()
                    .filter(p -> p.getSede().getId().equals(sedeId)).toList()
                : pedidoRepository.findBySedeIdOrderByCreadoEnDesc(sedeId);
        return pedidos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PedidoDetailResponse detalle(Long sedeId, Long pedidoId) {
        Pedido p = obtener(sedeId, pedidoId);
        Map<Long, Integer> posiciones = posicionesPorProducto(sedeId);
        List<PedidoDetalleResponse> detalles = p.getDetalles().stream()
                .map(d -> toDetalle(d, posiciones))
                .sorted(Comparator.comparing(
                        (PedidoDetalleResponse d) -> d.posicionNumero() == null ? Integer.MAX_VALUE : d.posicionNumero())
                        .thenComparing(PedidoDetalleResponse::nombre))
                .toList();
        return new PedidoDetailResponse(
                p.getId(), p.getNumeroFactura(), p.getCliente(), p.getEstado().name(),
                p.getOla().getCodigo(), p.getVolumenTotalCm3(),
                p.getCaja() == null ? null : p.getCaja().getId(),
                p.getCaja() == null ? null : p.getCaja().getNombre(),
                detalles);
    }

    @Transactional
    public void eliminar(Long sedeId, Long pedidoId) {
        Pedido p = obtener(sedeId, pedidoId);
        if (p.getOla().getEstado() == EstadoOla.CERRADA) {
            throw new IllegalArgumentException("No se puede eliminar: la ola está cerrada.");
        }
        if (p.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalArgumentException("No se puede eliminar: el pedido ya está en proceso.");
        }
        pedidoRepository.delete(p);
    }

    @Transactional(readOnly = true)
    public byte[] pickingListPdf(Long sedeId, Long pedidoId) {
        Pedido p = obtener(sedeId, pedidoId);
        Map<Long, Integer> posiciones = posicionesPorProducto(sedeId);
        return pdfService.generar(p, posiciones);
    }

    // ---------------------------------------------------------------- Helpers

    private Pedido obtener(Long sedeId, Long pedidoId) {
        return pedidoRepository.findByIdAndSedeId(pedidoId, sedeId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado en esta sede."));
    }

    /** Mapa productoId → número de posición (según la matrícula de la línea base). */
    private Map<Long, Integer> posicionesPorProducto(Long sedeId) {
        Map<Long, Integer> map = new HashMap<>();
        Linea base = lineaRepository.findBySedeIdAndTipo(sedeId, TipoLinea.BASE).orElse(null);
        if (base == null) { return map; }
        for (Matricula m : matriculaRepository.findByPosicionLineaIdOrderByPosicionNumero(base.getId())) {
            map.putIfAbsent(m.getProducto().getId(), m.getPosicion().getNumero());
        }
        return map;
    }

    private PedidoResponse toResponse(Pedido p) {
        return new PedidoResponse(
                p.getId(), p.getNumeroFactura(), p.getCliente(), p.getEstado().name(),
                p.getDetalles().size(), p.getVolumenTotalCm3(),
                p.getCaja() == null ? null : p.getCaja().getId(),
                p.getCaja() == null ? null : p.getCaja().getNombre());
    }

    private PedidoDetalleResponse toDetalle(PedidoDetalle d, Map<Long, Integer> posiciones) {
        return new PedidoDetalleResponse(
                d.getProducto().getId(), d.getProducto().getCodigoBarras(), d.getProducto().getNombre(),
                d.getCantidad(), d.getCantidadPickeada(), d.getEstado().name(),
                posiciones.get(d.getProducto().getId()));
    }
}
