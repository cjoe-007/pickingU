package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Pesaje: compara peso esperado (Σ peso×cantidad_pickeada) vs peso real ingresado.
 * También lista los pedidos INCOMPLETO con sus faltantes.
 */
@Service
public class PesajeService {

    private static final BigDecimal TOLERANCIA = new BigDecimal("0.02"); // 2%

    private final PedidoRepository pedidoRepository;
    private final PesajeRepository pesajeRepository;
    private final AsignacionRepository asignacionRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public PesajeService(PedidoRepository pedidoRepository,
                         PesajeRepository pesajeRepository,
                         AsignacionRepository asignacionRepository,
                         EmpresaRepository empresaRepository,
                         UsuarioRepository usuarioRepository,
                         AuditoriaService auditoriaService) {
        this.pedidoRepository = pedidoRepository;
        this.pesajeRepository = pesajeRepository;
        this.asignacionRepository = asignacionRepository;
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<PesajePendienteResponse> pendientes(Long empresaId) {
        return pedidoRepository.findByEmpresaIdAndEstadoInOrderByCreadoEnDesc(empresaId, List.of("COMPLETO", "INCOMPLETO"))
                .stream()
                .map(p -> new PesajePendienteResponse(p.getId(), p.getNumeroFactura(), p.getCliente(),
                        p.getEstado(), p.getCaja() != null ? p.getCaja().getNombre() : null, pesoEsperado(p)))
                .toList();
    }

    @Transactional
    public PesajeResultado pesar(Long empresaId, Long pesadorId, Long pedidoId, BigDecimal pesoReal) {
        Pedido pedido = pedidoRepository.findByIdAndEmpresaId(pedidoId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        BigDecimal esperado = pesoEsperado(pedido);
        BigDecimal dif = pesoReal.subtract(esperado).abs();
        BigDecimal tol = esperado.multiply(TOLERANCIA);
        String resultado = dif.compareTo(tol) <= 0 ? "OK" : "DIFERENCIA";

        Pesaje pesaje = new Pesaje();
        pesaje.setEmpresa(empresaRepository.getReferenceById(empresaId));
        pesaje.setPedido(pedido);
        pesaje.setPesoEsperadoGr(esperado);
        pesaje.setPesoRealGr(pesoReal);
        pesaje.setResultado(resultado);
        pesaje.setPesador(usuarioRepository.getReferenceById(pesadorId));
        pesajeRepository.save(pesaje);

        String antes = pedido.getEstado();
        pedido.setEstado("PESADO");
        pedidoRepository.save(pedido);

        auditoriaService.registrar(empresaId, pesadorId, "PESADOR", pedidoId, "PESAJE",
                antes, "PESADO", null, pesadorId, null, pesoReal, resultado);

        return new PesajeResultado(pedidoId, esperado, pesoReal, dif, resultado);
    }

    @Transactional(readOnly = true)
    public List<IncompletoResponse> incompletos(Long empresaId) {
        return pedidoRepository.findByEmpresaIdAndEstadoOrderByCreadoEnDesc(empresaId, "INCOMPLETO").stream()
                .map(p -> {
                    List<IncompletoFaltanteItem> faltantes = new ArrayList<>();
                    for (PedidoDetalle d : p.getDetalles()) {
                        BigDecimal falta = d.getCantidad().subtract(d.getCantidadPickeada());
                        if ("FALTANTE".equals(d.getEstadoProducto().getCodigo()) || falta.signum() > 0) {
                            faltantes.add(new IncompletoFaltanteItem(
                                    d.getProducto().getCodigoBarras(), d.getProducto().getNombre(),
                                    d.getCantidad(), d.getCantidadPickeada(), falta.max(BigDecimal.ZERO)));
                        }
                    }
                    String pickeador = asignacionRepository.findByPedidoId(p.getId())
                            .map(a -> a.getPickeador().getNombreCompleto()).orElse(null);
                    return new IncompletoResponse(p.getId(), p.getNumeroFactura(), p.getCliente(), pickeador, faltantes);
                })
                .toList();
    }

    private BigDecimal pesoEsperado(Pedido p) {
        BigDecimal total = BigDecimal.ZERO;
        for (PedidoDetalle d : p.getDetalles()) {
            BigDecimal peso = d.getProducto().getPesoGr();
            if (peso != null) {
                total = total.add(peso.multiply(d.getCantidadPickeada()));
            }
        }
        return total;
    }
}
