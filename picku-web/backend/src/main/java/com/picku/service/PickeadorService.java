package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Lógica del pickeador (wizard): pedidos asignados, recorrido, escaneo y faltantes. */
@Service
public class PickeadorService {

    private final AsignacionRepository asignacionRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final MatriculaRepository matriculaRepository;
    private final EstadoProductoRepository estadoProductoRepository;
    private final AuditoriaService auditoriaService;

    public PickeadorService(AsignacionRepository asignacionRepository,
                            PedidoRepository pedidoRepository,
                            PedidoDetalleRepository pedidoDetalleRepository,
                            MatriculaRepository matriculaRepository,
                            EstadoProductoRepository estadoProductoRepository,
                            AuditoriaService auditoriaService) {
        this.asignacionRepository = asignacionRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.matriculaRepository = matriculaRepository;
        this.estadoProductoRepository = estadoProductoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<PickeadorPedidoResponse> misPedidos(Long pickeadorId) {
        return asignacionRepository.findByPickeadorIdOrderByCreadoEnDesc(pickeadorId).stream()
                .map(a -> {
                    Pedido p = a.getPedido();
                    int items = p.getDetalles().size();
                    int pendientes = (int) p.getDetalles().stream()
                            .filter(d -> !esFinal(d.getEstadoProducto().getCodigo())).count();
                    return new PickeadorPedidoResponse(p.getId(), p.getNumeroFactura(), p.getCliente(),
                            p.getEstado(), items, pendientes, p.getCaja() != null ? p.getCaja().getNombre() : null);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WizardItemResponse> items(Long pickeadorId, Long pedidoId) {
        Pedido p = pedidoAutorizado(pickeadorId, pedidoId);
        return p.getDetalles().stream().map(d -> {
            Producto prod = d.getProducto();
            Matricula ubic = matriculaRepository.findByProductoId(prod.getId()).stream()
                    .min(Comparator.comparingInt((Matricula m) -> m.getPosicion().getLinea().getNumero())
                            .thenComparingInt(m -> m.getPosicion().getNumero()))
                    .orElse(null);
            Integer linea = ubic != null ? ubic.getPosicion().getLinea().getNumero() : null;
            Integer pos = ubic != null ? ubic.getPosicion().getNumero() : null;
            return new WizardItemResponse(d.getId(), prod.getCodigoBarras(), prod.getNombre(),
                    d.getCantidad(), d.getCantidadPickeada(), d.getEstadoProducto().getCodigo(), linea, pos);
        }).sorted(Comparator
                .comparingInt((WizardItemResponse w) -> w.lineaNumero() == null ? Integer.MAX_VALUE : w.lineaNumero())
                .thenComparingInt(w -> w.posicionNumero() == null ? Integer.MAX_VALUE : w.posicionNumero()))
                .toList();
    }

    @Transactional
    public PickResultado pick(Long pickeadorId, Long pedidoDetalleId, String codigoBarras) {
        PedidoDetalle det = pedidoDetalleRepository.findById(pedidoDetalleId)
                .orElseThrow(() -> new IllegalArgumentException("Ítem no encontrado."));
        Pedido pedido = det.getPedido();
        autorizar(pickeadorId, pedido);
        if (!det.getProducto().getCodigoBarras().equalsIgnoreCase(codigoBarras.trim())) {
            throw new IllegalArgumentException("El código escaneado no corresponde al producto.");
        }
        String antes = pedido.getEstado();
        det.setCantidadPickeada(det.getCantidad());
        det.setEstadoProducto(estado("PICKEADO"));
        pedidoDetalleRepository.save(det);
        derivar(pedido);
        auditoriaService.registrar(pedido.getEmpresa().getId(), pickeadorId, "PICKEADOR", pedido.getId(),
                "PICK", antes, pedido.getEstado(), pickeadorId, null, null, null, null);
        return new PickResultado(det.getId(), "PICKEADO", pedido.getEstado());
    }

    @Transactional
    public PickResultado faltante(Long pickeadorId, Long pedidoDetalleId, BigDecimal cantidadEncontrada) {
        PedidoDetalle det = pedidoDetalleRepository.findById(pedidoDetalleId)
                .orElseThrow(() -> new IllegalArgumentException("Ítem no encontrado."));
        Pedido pedido = det.getPedido();
        autorizar(pickeadorId, pedido);
        String antes = pedido.getEstado();
        det.setCantidadPickeada(cantidadEncontrada != null ? cantidadEncontrada : BigDecimal.ZERO);
        det.setEstadoProducto(estado("FALTANTE"));
        pedidoDetalleRepository.save(det);
        derivar(pedido);
        BigDecimal falta = det.getCantidad().subtract(det.getCantidadPickeada());
        auditoriaService.registrar(pedido.getEmpresa().getId(), pickeadorId, "PICKEADOR", pedido.getId(),
                "FALTANTE", antes, pedido.getEstado(), pickeadorId, null,
                det.getProducto().getNombre() + " (falta " + falta.stripTrailingZeros().toPlainString() + ")",
                null, null);
        return new PickResultado(det.getId(), "FALTANTE", pedido.getEstado());
    }

    // ---------- helpers ----------
    private Pedido pedidoAutorizado(Long pickeadorId, Long pedidoId) {
        Asignacion a = asignacionRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no está asignado."));
        if (!a.getPickeador().getId().equals(pickeadorId)) {
            throw new IllegalArgumentException("El pedido no está asignado a este pickeador.");
        }
        return a.getPedido();
    }

    private void autorizar(Long pickeadorId, Pedido pedido) {
        pedidoAutorizado(pickeadorId, pedido.getId());
    }

    private void derivar(Pedido p) {
        boolean anyFaltante = false, allPickeado = true, anyAvance = false;
        for (PedidoDetalle d : p.getDetalles()) {
            String cod = d.getEstadoProducto().getCodigo();
            if ("FALTANTE".equals(cod)) anyFaltante = true;
            if (!"PICKEADO".equals(cod)) allPickeado = false;
            if ("PICKEADO".equals(cod) || "FALTANTE".equals(cod) || d.getCantidadPickeada().signum() > 0) anyAvance = true;
        }
        String nuevo = anyFaltante ? "INCOMPLETO" : (allPickeado ? "COMPLETO" : (anyAvance ? "EN_PICKING" : "ASIGNADO"));
        p.setEstado(nuevo);
        pedidoRepository.save(p);
    }

    private EstadoProducto estado(String codigo) {
        short id = switch (codigo) {
            case "PENDIENTE" -> EstadoProducto.PENDIENTE;
            case "PICKEADO" -> EstadoProducto.PICKEADO;
            case "PARCIAL" -> EstadoProducto.PARCIAL;
            case "FALTANTE" -> EstadoProducto.FALTANTE;
            case "ANULADO" -> EstadoProducto.ANULADO;
            default -> throw new IllegalArgumentException("Estado inválido: " + codigo);
        };
        return estadoProductoRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Catálogo estado_producto incompleto."));
    }

    private static boolean esFinal(String codigo) {
        return "PICKEADO".equals(codigo) || "FALTANTE".equals(codigo) || "ANULADO".equals(codigo);
    }
}
