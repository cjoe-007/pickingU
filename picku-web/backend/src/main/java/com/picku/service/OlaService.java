package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Olas: pickeadores activos + asignación de pedidos (manual y automática) con
 * balanceo por cantidad de unidades. Un pedido no se divide entre pickeadores.
 */
@Service
public class OlaService {

    private final OlaRepository olaRepository;
    private final AsignacionRepository asignacionRepository;
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final AuditoriaService auditoriaService;

    public OlaService(OlaRepository olaRepository,
                      AsignacionRepository asignacionRepository,
                      PedidoRepository pedidoRepository,
                      UsuarioRepository usuarioRepository,
                      EmpresaRepository empresaRepository,
                      AuditoriaService auditoriaService) {
        this.olaRepository = olaRepository;
        this.asignacionRepository = asignacionRepository;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.auditoriaService = auditoriaService;
    }

    // ---------- Olas ----------
    @Transactional
    public OlaResponse crear(Long empresaId, Long matriculadorId, OlaCreateRequest req) {
        if (olaRepository.existsByEmpresaIdAndCodigo(empresaId, req.codigo())) {
            throw new IllegalArgumentException("Ya existe una ola con código " + req.codigo() + ".");
        }
        Ola o = new Ola();
        o.setEmpresa(empresaRepository.getReferenceById(empresaId));
        o.setCodigo(req.codigo());
        if (req.margenDesequilibrio() != null && req.margenDesequilibrio() > 0) {
            o.setMargenDesequilibrio(req.margenDesequilibrio());
        }
        o.setMatriculador(usuarioRepository.getReferenceById(matriculadorId));
        olaRepository.save(o);
        return new OlaResponse(o.getId(), o.getCodigo(), o.getEstado(), o.getMargenDesequilibrio(), 0, 0);
    }

    @Transactional(readOnly = true)
    public List<OlaResponse> listar(Long empresaId) {
        return olaRepository.findByEmpresaIdOrderByCreadoEnDesc(empresaId).stream()
                .map(o -> new OlaResponse(o.getId(), o.getCodigo(), o.getEstado(), o.getMargenDesequilibrio(),
                        o.getPickeadores().size(), asignacionRepository.findByOlaId(o.getId()).size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public OlaDetailResponse obtener(Long empresaId, Long id) {
        Ola o = getOla(empresaId, id);
        return new OlaDetailResponse(o.getId(), o.getCodigo(), o.getEstado(), o.getMargenDesequilibrio(),
                cargas(o), asignacionesDe(o));
    }

    @Transactional
    public OlaDetailResponse setPickeadores(Long empresaId, Long id, List<Long> ids) {
        Ola o = getOla(empresaId, id);
        Set<Usuario> nuevos = new HashSet<>();
        if (ids != null) {
            for (Long uid : ids) {
                Usuario u = usuarioRepository.findByIdAndEmpresaId(uid, empresaId)
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
                boolean esPick = u.getPerfiles().stream().anyMatch(p -> p.getCodigo().equals("PICKEADOR"));
                if (!esPick) {
                    throw new IllegalArgumentException("El usuario " + u.getNombreCompleto() + " no es pickeador.");
                }
                nuevos.add(u);
            }
        }
        o.getPickeadores().clear();
        o.getPickeadores().addAll(nuevos);
        olaRepository.save(o);
        return new OlaDetailResponse(o.getId(), o.getCodigo(), o.getEstado(), o.getMargenDesequilibrio(),
                cargas(o), asignacionesDe(o));
    }

    // ---------- Pedidos pendientes de asignar ----------
    @Transactional(readOnly = true)
    public List<PendientePedidoResponse> pendientes(Long empresaId) {
        return pedidoRepository.findByEmpresaIdAndEstadoOrderByCreadoEnDesc(empresaId, "PENDIENTE").stream()
                .map(p -> new PendientePedidoResponse(p.getId(), p.getNumeroFactura(), p.getCliente(),
                        p.getDetalles().size(), unidadesDe(p),
                        p.getCaja() != null ? p.getCaja().getNombre() : null))
                .toList();
    }

    // ---------- Asignación manual ----------
    @Transactional
    public AsignacionResultado asignarManual(Long empresaId, Long actorId, Long olaId, Long pedidoId, Long pickeadorId) {
        Ola ola = getOla(empresaId, olaId);
        if (ola.getPickeadores().isEmpty()) {
            throw new IllegalArgumentException("Define primero los pickeadores activos de la ola.");
        }
        Usuario pick = ola.getPickeadores().stream()
                .filter(u -> u.getId().equals(pickeadorId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El pickeador no está activo en esta ola."));
        Pedido pedido = pedidoRepository.findByIdAndEmpresaId(pedidoId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        if (asignacionRepository.existsByPedidoId(pedidoId)) {
            throw new IllegalArgumentException("El pedido ya está asignado.");
        }

        crearAsignacion(empresaId, actorId, ola, pedido, pick);

        List<CargaPickeador> cargas = cargas(ola);
        String alerta = alerta(cargas, ola.getMargenDesequilibrio());
        List<CargaPickeador> sugeridos = sugeridos(cargas);
        AsignacionResponse ar = new AsignacionResponse(null, pedido.getId(), pedido.getNumeroFactura(),
                pedido.getCliente(), unidadesDe(pedido), pick.getId(), pick.getNombreCompleto());
        return new AsignacionResultado(ar, alerta, sugeridos, cargas);
    }

    // ---------- Asignación automática (least-loaded / LPT) ----------
    @Transactional
    public List<CargaPickeador> asignarAutomatico(Long empresaId, Long actorId, Long olaId) {
        Ola ola = getOla(empresaId, olaId);
        List<Usuario> activos = new ArrayList<>(ola.getPickeadores());
        if (activos.isEmpty()) {
            throw new IllegalArgumentException("Define primero los pickeadores activos de la ola.");
        }
        Map<Long, BigDecimal> load = computeLoads(ola);

        List<Pedido> pend = pedidoRepository.findByEmpresaIdAndEstadoOrderByCreadoEnDesc(empresaId, "PENDIENTE");
        pend.sort(Comparator.comparing(this::unidadesDe).reversed()); // más grande primero

        for (Pedido p : pend) {
            Usuario menor = activos.stream()
                    .min(Comparator.comparing(u -> load.get(u.getId())))
                    .orElseThrow();
            crearAsignacion(empresaId, actorId, ola, p, menor);
            load.merge(menor.getId(), unidadesDe(p), BigDecimal::add);
        }
        return cargas(ola);
    }

    @Transactional
    public void desasignar(Long empresaId, Long asignacionId) {
        Asignacion a = asignacionRepository.findByIdAndEmpresaId(asignacionId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada."));
        Pedido pedido = a.getPedido();
        pedido.setEstado("PENDIENTE");
        pedidoRepository.save(pedido);
        asignacionRepository.delete(a);
    }

    // ---------- helpers ----------
    private void crearAsignacion(Long empresaId, Long actorId, Ola ola, Pedido pedido, Usuario pick) {
        String antes = pedido.getEstado();
        Asignacion a = new Asignacion();
        a.setEmpresa(empresaRepository.getReferenceById(empresaId));
        a.setOla(ola);
        a.setPedido(pedido);
        a.setPickeador(pick);
        asignacionRepository.save(a);
        pedido.setEstado("ASIGNADO");
        pedidoRepository.save(pedido);
        auditoriaService.registrar(empresaId, actorId, "MATRICULADOR", pedido.getId(), "ASIGNACION",
                antes, "ASIGNADO", pick.getId(), null, null, null, null);
    }

    private Ola getOla(Long empresaId, Long id) {
        return olaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Ola no encontrada."));
    }

    private BigDecimal unidadesDe(Pedido p) {
        return p.getDetalles().stream()
                .map(PedidoDetalle::getCantidad)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<Long, BigDecimal> computeLoads(Ola ola) {
        Map<Long, BigDecimal> load = new HashMap<>();
        for (Usuario u : ola.getPickeadores()) {
            load.put(u.getId(), BigDecimal.ZERO);
        }
        for (Asignacion a : asignacionRepository.findByOlaId(ola.getId())) {
            load.merge(a.getPickeador().getId(), unidadesDe(a.getPedido()), BigDecimal::add);
        }
        return load;
    }

    private List<CargaPickeador> cargas(Ola ola) {
        Map<Long, BigDecimal> load = new HashMap<>();
        Map<Long, Integer> count = new HashMap<>();
        for (Usuario u : ola.getPickeadores()) {
            load.put(u.getId(), BigDecimal.ZERO);
            count.put(u.getId(), 0);
        }
        for (Asignacion a : asignacionRepository.findByOlaId(ola.getId())) {
            Long pid = a.getPickeador().getId();
            if (load.containsKey(pid)) {
                load.merge(pid, unidadesDe(a.getPedido()), BigDecimal::add);
                count.merge(pid, 1, Integer::sum);
            }
        }
        return ola.getPickeadores().stream()
                .map(u -> new CargaPickeador(u.getId(), u.getNombreCompleto(),
                        count.getOrDefault(u.getId(), 0), load.getOrDefault(u.getId(), BigDecimal.ZERO)))
                .sorted(Comparator.comparing(CargaPickeador::unidades))
                .toList();
    }

    private List<AsignacionResponse> asignacionesDe(Ola ola) {
        return asignacionRepository.findByOlaId(ola.getId()).stream()
                .map(a -> new AsignacionResponse(a.getId(), a.getPedido().getId(),
                        a.getPedido().getNumeroFactura(), a.getPedido().getCliente(),
                        unidadesDe(a.getPedido()), a.getPickeador().getId(), a.getPickeador().getNombreCompleto()))
                .toList();
    }

    private String alerta(List<CargaPickeador> cargas, int margen) {
        if (cargas.size() < 2) return null;
        BigDecimal max = cargas.stream().map(CargaPickeador::unidades).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal min = cargas.stream().map(CargaPickeador::unidades).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal dif = max.subtract(min);
        return dif.compareTo(BigDecimal.valueOf(margen)) > 0
                ? "El desequilibrio (" + dif.stripTrailingZeros().toPlainString()
                    + " unidades) supera el margen (" + margen + "). Hay pickeadores con menos carga."
                : null;
    }

    private List<CargaPickeador> sugeridos(List<CargaPickeador> cargas) {
        if (cargas.isEmpty()) return List.of();
        BigDecimal total = cargas.stream().map(CargaPickeador::unidades).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal promedio = total.divide(BigDecimal.valueOf(cargas.size()), 2, RoundingMode.HALF_UP);
        return cargas.stream().filter(c -> c.unidades().compareTo(promedio) < 0).toList();
    }
}
