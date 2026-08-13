package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PesadorService {

    private static final BigDecimal TOLERANCIA_PESO = new BigDecimal("0.02"); // 2%

    private final LineaSacadoRepository lineaRepository;
    private final PosicionOrdenRepository posicionRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final MovimientoPickingRepository movimientoRepository;
    private final EstadoProductoRepository estadoProductoRepository;
    private final EstadoService estadoService;

    public PesadorService(LineaSacadoRepository lineaRepository,
                          PosicionOrdenRepository posicionRepository,
                          PedidoDetalleRepository pedidoDetalleRepository,
                          MovimientoPickingRepository movimientoRepository,
                          EstadoProductoRepository estadoProductoRepository,
                          EstadoService estadoService) {
        this.lineaRepository = lineaRepository;
        this.posicionRepository = posicionRepository;
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.movimientoRepository = movimientoRepository;
        this.estadoProductoRepository = estadoProductoRepository;
        this.estadoService = estadoService;
    }

    @Transactional(readOnly = true)
    public List<LineaAsignadaResponse> lineasAsignadas(Usuario usuario) {
        return lineaRepository.findByPesadorIdOrderByNumero(usuario.getId()).stream()
                .map(l -> new LineaAsignadaResponse(
                        l.getId(), l.getNumero(), l.getTipo(),
                        l.getOla().getId(), l.getOla().getCodigo(), l.getEstado(),
                        posicionRepository.findByLineaSacadoId(l.getId()).size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PickingItemResponse> pickingList(Long lineaId, Usuario usuario) {
        LineaSacado linea = getLineaAutorizada(lineaId, usuario);

        // Consolida por producto y guarda el reparto por orden (base + espejos).
        Map<Long, List<PickingOrdenResponse>> ordenesPorProducto = new LinkedHashMap<>();
        Map<Long, Producto> productos = new LinkedHashMap<>();
        Map<Long, BigDecimal> total = new LinkedHashMap<>();
        Map<Long, BigDecimal> pendiente = new LinkedHashMap<>();

        for (PosicionOrden pos : posicionRepository.findByLineaSacadoId(linea.getId())) {
            Pedido pedido = pos.getPedido();
            for (PedidoDetalle det : pedido.getDetalles()) {
                Producto prod = det.getProducto();
                Long pid = prod.getId();
                productos.putIfAbsent(pid, prod);
                ordenesPorProducto.computeIfAbsent(pid, k -> new ArrayList<>())
                        .add(new PickingOrdenResponse(
                                det.getId(), pedido.getNumeroOrden(), pos.getNumeroPosicion(),
                                det.getCantidadSolicitada(), det.getCantidadPickeada(),
                                det.getEstadoProducto().getCodigo()));
                total.merge(pid, det.getCantidadSolicitada(), BigDecimal::add);
                BigDecimal falta = det.getCantidadSolicitada().subtract(det.getCantidadPickeada());
                pendiente.merge(pid, falta.max(BigDecimal.ZERO), BigDecimal::add);
            }
        }

        List<PickingItemResponse> items = new ArrayList<>();
        for (Long pid : productos.keySet()) {
            Producto p = productos.get(pid);
            items.add(new PickingItemResponse(
                    p.getId(), p.getSku(), p.getCodigoBarras(), p.getDescripcion(),
                    total.get(pid), pendiente.get(pid), ordenesPorProducto.get(pid)));
        }
        return items;
    }

    @Transactional
    public PickResultado registrarPick(PickRequest req, Usuario usuario) {
        PedidoDetalle det = pedidoDetalleRepository.findById(req.pedidoDetalleId())
                .orElseThrow(() -> new IllegalArgumentException("Detalle de pedido no encontrado."));

        PosicionOrden pos = posicionRepository.findFirstByPedidoId(det.getPedido().getId())
                .orElseThrow(() -> new IllegalArgumentException("La orden no está matriculada en ninguna línea."));
        LineaSacado linea = pos.getLineaSacado();
        autorizar(linea, usuario);

        BigDecimal cantidad = req.cantidad() != null ? req.cantidad() : BigDecimal.ZERO;
        BigDecimal nuevaPickeada = det.getCantidadPickeada().add(cantidad);

        String codigoEstado;
        if ("FALTANTE".equalsIgnoreCase(req.estado())) {
            codigoEstado = "FALTANTE";
        } else if (nuevaPickeada.compareTo(det.getCantidadSolicitada()) >= 0) {
            codigoEstado = "PICKEADO";
        } else {
            codigoEstado = "PARCIAL";
        }
        EstadoProducto estado = estadoPorCodigo(codigoEstado);

        det.setCantidadPickeada(nuevaPickeada);
        det.setEstadoProducto(estado);
        pedidoDetalleRepository.save(det);

        // Peso (check-weighing) opcional
        Producto producto = det.getProducto();
        BigDecimal esperado = null;
        String resultadoPeso = "NA";
        if (req.pesoFisicoGr() != null && producto.getPesoUnitarioGr() != null) {
            esperado = producto.getPesoUnitarioGr().multiply(cantidad);
            BigDecimal diff = req.pesoFisicoGr().subtract(esperado).abs();
            BigDecimal tol = esperado.multiply(TOLERANCIA_PESO);
            resultadoPeso = diff.compareTo(tol) <= 0 ? "OK" : "FUERA_TOLERANCIA";
        }

        MovimientoPicking mov = new MovimientoPicking();
        mov.setPedidoDetalle(det);
        mov.setLineaSacado(linea);
        mov.setPosicionOrden(pos);
        mov.setProducto(producto);
        mov.setUsuario(usuario);
        mov.setCantidad(cantidad);
        mov.setPesoEsperadoGr(esperado);
        mov.setPesoFisicoGr(req.pesoFisicoGr());
        mov.setResultadoPeso(resultadoPeso);
        mov.setEstadoResultante(estado);
        movimientoRepository.save(mov);

        // Deriva el estado del pedido (y de la ola) tras el saque.
        estadoService.recalcularPedido(det.getPedido().getId());

        return new PickResultado(det.getId(), nuevaPickeada, estado.getCodigo(), resultadoPeso);
    }

    // ---------- helpers ----------

    private LineaSacado getLineaAutorizada(Long lineaId, Usuario usuario) {
        LineaSacado linea = lineaRepository.findById(lineaId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        autorizar(linea, usuario);
        return linea;
    }

    private void autorizar(LineaSacado linea, Usuario usuario) {
        boolean esAdmin = usuario.getPerfiles().stream().anyMatch(p -> p.getCodigo().equals("ADMIN"));
        boolean esSuLinea = linea.getPesador() != null && linea.getPesador().getId().equals(usuario.getId());
        if (!esAdmin && !esSuLinea) {
            throw new IllegalArgumentException("La línea no está asignada a este pesador.");
        }
    }

    private EstadoProducto estadoPorCodigo(String codigo) {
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
}
