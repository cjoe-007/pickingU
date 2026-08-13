package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OlaService {

    private final OlaRepository olaRepository;
    private final PedidoRepository pedidoRepository;
    private final LineaSacadoRepository lineaRepository;
    private final PosicionOrdenRepository posicionRepository;

    public OlaService(OlaRepository olaRepository,
                      PedidoRepository pedidoRepository,
                      LineaSacadoRepository lineaRepository,
                      PosicionOrdenRepository posicionRepository) {
        this.olaRepository = olaRepository;
        this.pedidoRepository = pedidoRepository;
        this.lineaRepository = lineaRepository;
        this.posicionRepository = posicionRepository;
    }

    @Transactional
    public OlaResponse crear(OlaCreateRequest req, Usuario matriculador) {
        if (olaRepository.existsByCodigo(req.codigo())) {
            throw new IllegalArgumentException("Ya existe una ola con código " + req.codigo());
        }
        Ola o = new Ola();
        o.setCodigo(req.codigo());
        if (req.metodo() != null && !req.metodo().isBlank()) {
            o.setMetodo(req.metodo());
        }
        o.setMatriculador(matriculador);
        olaRepository.save(o);
        return toResponse(o);
    }

    @Transactional(readOnly = true)
    public List<OlaResponse> listar() {
        return olaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OlaResponse obtener(Long id) {
        return toResponse(getOla(id));
    }

    @Transactional
    public void asignarPedidos(Long olaId, List<Long> pedidoIds) {
        Ola o = getOla(olaId);
        for (Long pid : pedidoIds) {
            Pedido p = pedidoRepository.findById(pid)
                    .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + pid));
            if (p.getOla() != null && !p.getOla().getId().equals(olaId)) {
                throw new IllegalArgumentException(
                        "El pedido " + p.getNumeroOrden() + " ya pertenece a otra ola.");
            }
            p.setOla(o);
            pedidoRepository.save(p);
        }
    }

    @Transactional
    public LineaResponse crearLinea(Long olaId, LineaCreateRequest req) {
        Ola o = getOla(olaId);
        if (lineaRepository.existsByOlaIdAndNumero(olaId, req.numero())) {
            throw new IllegalArgumentException("Ya existe la línea " + req.numero() + " en esta ola.");
        }
        LineaSacado l = new LineaSacado();
        l.setOla(o);
        l.setNumero(req.numero());

        boolean espejo = "ESPEJO".equalsIgnoreCase(req.tipo());
        if (espejo) {
            if (req.lineaOrigenId() == null) {
                throw new IllegalArgumentException("Una línea espejo requiere lineaOrigenId.");
            }
            LineaSacado base = lineaRepository.findById(req.lineaOrigenId())
                    .orElseThrow(() -> new IllegalArgumentException("Línea base no encontrada."));
            if (!base.getOla().getId().equals(olaId)) {
                throw new IllegalArgumentException("La línea base pertenece a otra ola.");
            }
            l.setTipo("ESPEJO");
            l.setLineaOrigen(base);
        } else {
            l.setTipo("BASE");
        }
        lineaRepository.save(l);
        return toLineaResponse(l);
    }

    @Transactional
    public void matricular(Long olaId, MatriculaRequest req) {
        LineaSacado linea = lineaRepository.findById(req.lineaSacadoId())
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        if (!linea.getOla().getId().equals(olaId)) {
            throw new IllegalArgumentException("La línea no pertenece a la ola.");
        }
        for (MatriculaRequest.Asignacion asg : req.asignaciones()) {
            Pedido p = pedidoRepository.findById(asg.pedidoId())
                    .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + asg.pedidoId()));
            if (p.getOla() == null || !p.getOla().getId().equals(olaId)) {
                throw new IllegalArgumentException(
                        "El pedido " + p.getNumeroOrden() + " no pertenece a la ola.");
            }
            // Regla del método: la orden NO se parte entre estaciones, pero SÍ puede
            // ocupar varias gavetas (posiciones) de su MISMA línea.
            boolean enOtraLinea = posicionRepository.findByPedidoId(p.getId()).stream()
                    .anyMatch(e -> !e.getLineaSacado().getId().equals(linea.getId()));
            if (enOtraLinea) {
                throw new IllegalArgumentException("La orden " + p.getNumeroOrden()
                        + " ya está en otra línea; no se puede partir entre estaciones.");
            }
            var ocupada = posicionRepository.findByLineaSacadoIdAndNumeroPosicion(linea.getId(), asg.numeroPosicion());
            if (ocupada.isPresent()) {
                if (!ocupada.get().getPedido().getId().equals(p.getId())) {
                    throw new IllegalArgumentException("La posición " + asg.numeroPosicion()
                            + " ya está ocupada en la línea " + linea.getNumero());
                }
                continue; // esa posición ya es de este pedido
            }
            PosicionOrden po = new PosicionOrden();
            po.setLineaSacado(linea);
            po.setNumeroPosicion(asg.numeroPosicion());
            po.setPedido(p);
            posicionRepository.saveAndFlush(po);
        }
    }

    @Transactional
    public void liberar(Long olaId) {
        Ola o = getOla(olaId);
        o.setEstado("EN_PROCESO");
        olaRepository.save(o);
    }

    // ---------- helpers ----------

    private Ola getOla(Long id) {
        return olaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ola no encontrada: " + id));
    }

    private OlaResponse toResponse(Ola o) {
        List<LineaResponse> lineas = lineaRepository.findByOlaIdOrderByNumero(o.getId())
                .stream().map(this::toLineaResponse).toList();
        return new OlaResponse(o.getId(), o.getCodigo(), o.getMetodo(), o.getEstado(), lineas);
    }

    private LineaResponse toLineaResponse(LineaSacado l) {
        List<PosicionResponse> posiciones = posicionRepository.findByLineaSacadoId(l.getId())
                .stream()
                .map(po -> new PosicionResponse(
                        po.getNumeroPosicion(),
                        po.getPedido().getId(),
                        po.getPedido().getNumeroOrden()))
                .toList();
        Long origenId = l.getLineaOrigen() != null ? l.getLineaOrigen().getId() : null;
        return new LineaResponse(l.getId(), l.getNumero(), l.getTipo(), origenId, l.getEstado(), posiciones);
    }
}
