package com.picku.service;

import com.picku.domain.EstadoDetalle;
import com.picku.domain.EstadoPedido;
import com.picku.domain.Linea;
import com.picku.domain.Matricula;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.TipoLinea;
import com.picku.domain.Usuario;
import com.picku.repository.LineaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.PedidoDetalleRepository;
import com.picku.repository.PedidoRepository;
import com.picku.web.dto.LineaScanResponse;
import com.picku.web.dto.PickResultado;
import com.picku.web.dto.WizardItem;
import com.picku.web.dto.WizardResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Picking por escaneo: el pickeador escanea LÍNEA (ubica empresa/sede), luego
 * FACTURA (anti-doble-pickeo) y confirma cada PRODUCTO matriculado por su código.
 */
@Service
public class PickeadorService {

    private final LineaRepository lineaRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final MatriculaRepository matriculaRepository;
    private final AuditoriaService auditoriaService;

    public PickeadorService(LineaRepository lineaRepository,
                            PedidoRepository pedidoRepository,
                            PedidoDetalleRepository pedidoDetalleRepository,
                            MatriculaRepository matriculaRepository,
                            AuditoriaService auditoriaService) {
        this.lineaRepository = lineaRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.matriculaRepository = matriculaRepository;
        this.auditoriaService = auditoriaService;
    }

    // 1) Escanear línea → desbloquea y ubica empresa/sede/línea.
    @Transactional(readOnly = true)
    public LineaScanResponse escanearLinea(Usuario pickeador, String codigo) {
        Linea linea = resolverLinea(pickeador, codigo);
        var sede = linea.getSede();
        return new LineaScanResponse(
                linea.getId(), linea.getNumero(), linea.getTipo().name(), linea.getCodigoBarras(),
                sede.getId(), sede.getNombre(), sede.getEmpresa().getNombre());
    }

    // 2) Escanear factura → anti-doble-pickeo y asignación.
    @Transactional
    public WizardResponse escanearFactura(Usuario pickeador, String lineaCodigo, String numeroFactura) {
        Linea linea = resolverLinea(pickeador, lineaCodigo);
        Long sedeId = linea.getSede().getId();
        Pedido pedido = pedidoRepository.findBySedeIdAndNumeroFactura(sedeId, numeroFactura.trim())
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada en esta sede."));

        if (pedido.getPickeador() != null && !pedido.getPickeador().getId().equals(pickeador.getId())) {
            throw new IllegalArgumentException(
                    "La factura ya la está pickeando " + pedido.getPickeador().getNombreCompleto() + ".");
        }
        if (pedido.getPickeador() == null) {
            pedido.setPickeador(pickeador);
            if (pedido.getEstado() == EstadoPedido.PENDIENTE) {
                pedido.setEstado(EstadoPedido.EN_PROCESO);
            }
            pedidoRepository.save(pedido);
            auditoriaService.tomaFactura(pickeador, pedido, linea.getId());
        }
        return wizard(pedido);
    }

    // 3) Reconsultar el wizard de un pedido propio.
    @Transactional(readOnly = true)
    public WizardResponse items(Usuario pickeador, Long pedidoId) {
        Pedido pedido = pedidoPropio(pickeador, pedidoId);
        return wizard(pedido);
    }

    // 4) Confirmar un producto escaneando su código.
    @Transactional
    public PickResultado pick(Usuario pickeador, Long pedidoId, String codigo) {
        Pedido pedido = pedidoPropio(pickeador, pedidoId);
        Map<Long, Integer> posiciones = posicionesPorProducto(pedido.getSede().getId());
        String cod = codigo.trim();

        List<PedidoDetalle> delPedido = pedido.getDetalles().stream()
                .filter(d -> d.getProducto().getCodigoBarras().equals(cod))
                .toList();
        if (delPedido.isEmpty()) {
            throw new IllegalArgumentException("Ese producto no pertenece a la factura.");
        }
        PedidoDetalle detalle = delPedido.stream()
                .filter(d -> posiciones.containsKey(d.getProducto().getId()))
                .filter(d -> d.getEstado() != EstadoDetalle.FALTANTE)
                .filter(d -> d.getCantidadPickeada() < d.getCantidad())
                .findFirst()
                .orElse(null);
        if (detalle == null) {
            boolean matriculado = delPedido.stream().anyMatch(d -> posiciones.containsKey(d.getProducto().getId()));
            throw new IllegalArgumentException(matriculado
                    ? "Ese producto ya está completo."
                    : "Ese producto no está matriculado en la línea.");
        }

        detalle.setCantidadPickeada(detalle.getCantidadPickeada() + 1);
        boolean completado = detalle.getCantidadPickeada() >= detalle.getCantidad();
        if (completado) {
            detalle.setEstado(EstadoDetalle.PICKEADO);
        }
        pedidoDetalleRepository.save(detalle);
        recomputarEstado(pedido, posiciones);
        if (completado) {
            auditoriaService.pick(pickeador, pedido, null, detalle.getProducto().getNombre());
        }
        return resultado(detalle, pedido);
    }

    // 5) Marcar faltante → pedido INCOMPLETO.
    @Transactional
    public PickResultado faltante(Usuario pickeador, Long pedidoDetalleId, Integer cantidadEncontrada) {
        PedidoDetalle detalle = pedidoDetalleRepository.findById(pedidoDetalleId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        Pedido pedido = detalle.getPedido();
        validarPropio(pickeador, pedido);

        if (cantidadEncontrada != null) {
            int c = Math.max(0, Math.min(cantidadEncontrada, detalle.getCantidad()));
            detalle.setCantidadPickeada(c);
        }
        detalle.setEstado(EstadoDetalle.FALTANTE);
        pedidoDetalleRepository.save(detalle);
        recomputarEstado(pedido, posicionesPorProducto(pedido.getSede().getId()));
        int faltan = detalle.getCantidad() - detalle.getCantidadPickeada();
        auditoriaService.faltante(pickeador, pedido, null,
                detalle.getProducto().getNombre() + " — faltan " + faltan);
        return resultado(detalle, pedido);
    }

    // ---------------------------------------------------------------- Helpers

    private Linea resolverLinea(Usuario pickeador, String codigo) {
        Linea linea = lineaRepository.findByCodigoBarras(codigo.trim())
                .orElseThrow(() -> new IllegalArgumentException("Línea no reconocida."));
        if (pickeador.getEmpresa() == null
                || !linea.getSede().getEmpresa().getId().equals(pickeador.getEmpresa().getId())) {
            throw new AccessDeniedException("La línea no pertenece a tu empresa.");
        }
        return linea;
    }

    private Pedido pedidoPropio(Usuario pickeador, Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        validarPropio(pickeador, pedido);
        return pedido;
    }

    private void validarPropio(Usuario pickeador, Pedido pedido) {
        if (pickeador.getEmpresa() == null
                || !pedido.getSede().getEmpresa().getId().equals(pickeador.getEmpresa().getId())) {
            throw new AccessDeniedException("El pedido no pertenece a tu empresa.");
        }
        if (pedido.getPickeador() == null || !pedido.getPickeador().getId().equals(pickeador.getId())) {
            throw new IllegalArgumentException("Ese pedido no está asignado a ti; escanéalo primero.");
        }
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

    private void recomputarEstado(Pedido pedido, Map<Long, Integer> posiciones) {
        List<PedidoDetalle> relevantes = pedido.getDetalles().stream()
                .filter(d -> posiciones.containsKey(d.getProducto().getId()))
                .toList();
        EstadoPedido estado;
        if (relevantes.stream().anyMatch(d -> d.getEstado() == EstadoDetalle.FALTANTE)) {
            estado = EstadoPedido.INCOMPLETO;
        } else if (!relevantes.isEmpty() && relevantes.stream().allMatch(d -> d.getEstado() == EstadoDetalle.PICKEADO)) {
            estado = EstadoPedido.PICKEADO;
        } else {
            estado = EstadoPedido.EN_PROCESO;
        }
        pedido.setEstado(estado);
        pedidoRepository.save(pedido);
    }

    private WizardResponse wizard(Pedido pedido) {
        Map<Long, Integer> posiciones = posicionesPorProducto(pedido.getSede().getId());
        List<WizardItem> items = pedido.getDetalles().stream()
                .filter(d -> posiciones.containsKey(d.getProducto().getId()))
                .map(d -> new WizardItem(
                        d.getId(), d.getProducto().getId(), d.getProducto().getCodigoBarras(),
                        d.getProducto().getNombre(), d.getCantidad(), d.getCantidadPickeada(),
                        d.getEstado().name(), posiciones.get(d.getProducto().getId())))
                .sorted(Comparator.comparing(WizardItem::posicionNumero))
                .toList();
        int noMatriculados = (int) pedido.getDetalles().stream()
                .filter(d -> !posiciones.containsKey(d.getProducto().getId()))
                .count();
        return new WizardResponse(
                pedido.getId(), pedido.getNumeroFactura(), pedido.getCliente(), pedido.getEstado().name(),
                pedido.getCaja() == null ? null : pedido.getCaja().getNombre(),
                noMatriculados, items);
    }

    private PickResultado resultado(PedidoDetalle d, Pedido pedido) {
        return new PickResultado(
                d.getId(), d.getProducto().getCodigoBarras(), d.getCantidad(),
                d.getCantidadPickeada(), d.getEstado().name(), pedido.getEstado().name());
    }
}
