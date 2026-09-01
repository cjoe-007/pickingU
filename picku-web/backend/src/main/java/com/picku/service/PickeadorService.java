package com.picku.service;

import com.picku.domain.EstadoDetalle;
import com.picku.domain.EstadoOla;
import com.picku.domain.EstadoPedido;
import com.picku.domain.Linea;
import com.picku.domain.Matricula;
import com.picku.domain.Ola;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.TipoLinea;
import com.picku.domain.Usuario;
import com.picku.repository.LineaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.OlaRepository;
import com.picku.repository.PedidoDetalleRepository;
import com.picku.repository.PedidoRepository;
import com.picku.web.dto.LineaScanResponse;
import com.picku.web.dto.PickResultado;
import com.picku.web.dto.WizardItem;
import com.picku.web.dto.WizardResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Picking por escaneo: el pickeador escanea LÍNEA (ubica empresa/sede), luego
 * FACTURA (anti-doble-pickeo) y confirma cada PRODUCTO por su código. Se muestran
 * todos los productos de la factura; los no matriculados aparecen sin posición.
 */
@Service
public class PickeadorService {

    private final LineaRepository lineaRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final MatriculaRepository matriculaRepository;
    private final OlaRepository olaRepository;
    private final AuditoriaService auditoriaService;

    public PickeadorService(LineaRepository lineaRepository,
                            PedidoRepository pedidoRepository,
                            PedidoDetalleRepository pedidoDetalleRepository,
                            MatriculaRepository matriculaRepository,
                            OlaRepository olaRepository,
                            AuditoriaService auditoriaService) {
        this.lineaRepository = lineaRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.matriculaRepository = matriculaRepository;
        this.olaRepository = olaRepository;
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
        validarOlaAbierta(pedido);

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
        validarOlaAbierta(pedido);
        String cod = codigo.trim();

        List<PedidoDetalle> delPedido = pedido.getDetalles().stream()
                .filter(d -> d.getProducto().getCodigoBarras().equals(cod))
                .toList();
        if (delPedido.isEmpty()) {
            throw new IllegalArgumentException("Ese producto no pertenece a la factura.");
        }
        if (delPedido.stream().noneMatch(d -> d.getProducto().isPickeable())) {
            throw new IllegalArgumentException("Ese producto no está habilitado para pickeo.");
        }
        PedidoDetalle detalle = delPedido.stream()
                .filter(d -> d.getProducto().isPickeable())
                .filter(d -> d.getEstado() != EstadoDetalle.FALTANTE)
                .filter(d -> d.getCantidadPickeada() < d.getCantidad())
                .findFirst()
                .orElse(null);
        if (detalle == null) {
            boolean faltante = delPedido.stream().anyMatch(d -> d.getEstado() == EstadoDetalle.FALTANTE);
            throw new IllegalArgumentException(faltante
                    ? "Ese producto está marcado como faltante. Usa Deshacer para volver a pickearlo."
                    : "Ese producto ya está completo.");
        }

        detalle.setCantidadPickeada(detalle.getCantidadPickeada() + 1);
        boolean completado = detalle.getCantidadPickeada() >= detalle.getCantidad();
        if (completado) {
            detalle.setEstado(EstadoDetalle.PICKEADO);
        }
        pedidoDetalleRepository.save(detalle);
        recomputarEstado(pedido);
        if (completado) {
            auditoriaService.pick(pickeador, pedido, null, detalle.getProducto().getNombre());
        }
        cerrarOlaSiCompleta(pedido, pickeador);
        return resultado(detalle, pedido);
    }

    // 5) Marcar faltante → pedido INCOMPLETO.
    @Transactional
    public PickResultado faltante(Usuario pickeador, Long pedidoDetalleId, Integer cantidadEncontrada) {
        PedidoDetalle detalle = pedidoDetalleRepository.findById(pedidoDetalleId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        Pedido pedido = detalle.getPedido();
        validarPropio(pickeador, pedido);
        validarOlaAbierta(pedido);

        if (cantidadEncontrada != null) {
            int c = Math.max(0, Math.min(cantidadEncontrada, detalle.getCantidad()));
            detalle.setCantidadPickeada(c);
        }
        detalle.setEstado(EstadoDetalle.FALTANTE);
        pedidoDetalleRepository.save(detalle);
        recomputarEstado(pedido);
        int faltan = detalle.getCantidad() - detalle.getCantidadPickeada();
        auditoriaService.faltante(pickeador, pedido, null,
                detalle.getProducto().getNombre() + " — faltan " + faltan);
        cerrarOlaSiCompleta(pedido, pickeador);
        return resultado(detalle, pedido);
    }

    // 6) Deshacer un pickeo (vuelve la línea a PENDIENTE). En cualquier momento salvo si ya se pesó.
    @Transactional
    public PickResultado deshacer(Usuario pickeador, Long pedidoDetalleId) {
        PedidoDetalle detalle = pedidoDetalleRepository.findById(pedidoDetalleId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        Pedido pedido = detalle.getPedido();
        validarPropio(pickeador, pedido);
        validarOlaAbierta(pedido);
        if (pedido.getEstado() == EstadoPedido.PESADO) {
            throw new IllegalArgumentException("El pedido ya fue pesado; no se puede deshacer.");
        }
        detalle.setCantidadPickeada(0);
        detalle.setEstado(EstadoDetalle.PENDIENTE);
        pedidoDetalleRepository.save(detalle);
        recomputarEstado(pedido);
        auditoriaService.deshacer(pickeador, pedido, detalle.getProducto().getNombre());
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

    /** Con la ola CERRADA no se permite ninguna acción de picking (solo el admin puede reabrir). */
    private void validarOlaAbierta(Pedido pedido) {
        if (pedido.getOla().getEstado() != EstadoOla.ABIERTA) {
            throw new IllegalArgumentException(
                    "La ola está cerrada; pide al administrador que la reabra.");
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

    /** Estado del pedido según sus líneas PICKEABLES (las no pickeables no cuentan). */
    private void recomputarEstado(Pedido pedido) {
        List<PedidoDetalle> pickeables = pedido.getDetalles().stream()
                .filter(d -> d.getProducto().isPickeable())
                .toList();
        EstadoPedido estado;
        if (pickeables.stream().anyMatch(d -> d.getEstado() == EstadoDetalle.FALTANTE)) {
            estado = EstadoPedido.INCOMPLETO;
        } else if (pickeables.stream().allMatch(d -> d.getEstado() == EstadoDetalle.PICKEADO)) {
            estado = EstadoPedido.PICKEADO;   // allMatch sobre lista vacía = true (nada que pickear)
        } else {
            estado = EstadoPedido.EN_PROCESO;
        }
        pedido.setEstado(estado);
        pedidoRepository.save(pedido);
    }

    /** Si todas las facturas de la ola terminaron de pickearse, cierra la ola automáticamente. */
    private void cerrarOlaSiCompleta(Pedido pedido, Usuario actor) {
        Ola ola = pedido.getOla();
        if (ola.getEstado() != EstadoOla.ABIERTA) {
            return;
        }
        List<Pedido> pedidos = pedidoRepository.findByOlaIdOrderByNumeroFactura(ola.getId());
        if (pedidos.isEmpty()) {
            return;
        }
        boolean quedaPendiente = pedidos.stream().anyMatch(p ->
                p.getEstado() == EstadoPedido.PENDIENTE || p.getEstado() == EstadoPedido.EN_PROCESO);
        if (quedaPendiente) {
            return;
        }
        ola.setEstado(EstadoOla.CERRADA);
        ola.setCerradoEn(OffsetDateTime.now(ZoneOffset.UTC));
        olaRepository.save(ola);
        auditoriaService.olaCerrada(actor, ola);
    }

    private WizardResponse wizard(Pedido pedido) {
        Map<Long, Integer> posiciones = posicionesPorProducto(pedido.getSede().getId());
        List<WizardItem> items = pedido.getDetalles().stream()
                .map(d -> new WizardItem(
                        d.getId(), d.getProducto().getId(), d.getProducto().getCodigoBarras(),
                        d.getProducto().getNombre(), d.getCantidad(), d.getCantidadPickeada(),
                        d.getEstado().name(), posiciones.get(d.getProducto().getId()),
                        d.getProducto().isPickeable()))
                // Matriculados primero (por posición), luego los sin posición (s/p).
                .sorted(Comparator.comparing(
                        (WizardItem w) -> w.posicionNumero() == null ? Integer.MAX_VALUE : w.posicionNumero())
                        .thenComparing(WizardItem::nombre))
                .toList();
        int sinPosicion = (int) items.stream().filter(w -> w.posicionNumero() == null).count();
        return new WizardResponse(
                pedido.getId(), pedido.getNumeroFactura(), pedido.getCliente(), pedido.getEstado().name(),
                pedido.getCaja() == null ? null : pedido.getCaja().getNombre(),
                sinPosicion, items);
    }

    private PickResultado resultado(PedidoDetalle d, Pedido pedido) {
        return new PickResultado(
                d.getId(), d.getProducto().getCodigoBarras(), d.getCantidad(),
                d.getCantidadPickeada(), d.getEstado().name(), pedido.getEstado().name());
    }
}
