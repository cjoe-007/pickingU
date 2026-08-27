package com.picku.service;

import com.picku.domain.EstadoPedido;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.Pesaje;
import com.picku.domain.Usuario;
import com.picku.repository.PedidoRepository;
import com.picku.repository.PesajeRepository;
import com.picku.repository.SedeRepository;
import com.picku.web.dto.IncompletoFaltante;
import com.picku.web.dto.IncompletoResponse;
import com.picku.web.dto.PesajePendienteResponse;
import com.picku.web.dto.PesajeResultado;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Pesaje por sede. Peso esperado = Σ(peso_producto × cantidad_pickeada) + peso de la caja.
 * Se compara con el peso real: OK si la diferencia está dentro de la tolerancia %.
 */
@Service
public class PesajeService {

    private final PedidoRepository pedidoRepository;
    private final PesajeRepository pesajeRepository;
    private final SedeRepository sedeRepository;
    private final AuditoriaService auditoriaService;

    @Value("${picku.pesaje.tolerancia-pct:2}")
    private double toleranciaPct;

    public PesajeService(PedidoRepository pedidoRepository,
                         PesajeRepository pesajeRepository,
                         SedeRepository sedeRepository,
                         AuditoriaService auditoriaService) {
        this.pedidoRepository = pedidoRepository;
        this.pesajeRepository = pesajeRepository;
        this.sedeRepository = sedeRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<PesajePendienteResponse> pendientes(Long sedeId) {
        return pedidoRepository.findBySedeIdAndEstadoOrderByCreadoEnDesc(sedeId, EstadoPedido.PICKEADO).stream()
                .map(p -> new PesajePendienteResponse(
                        p.getId(), p.getNumeroFactura(), p.getCliente(), p.getEstado().name(),
                        p.getCaja() == null ? null : p.getCaja().getNombre(),
                        p.getCaja() == null ? null : p.getCaja().getPesoGr(),
                        pesoEsperado(p)))
                .toList();
    }

    @Transactional
    public PesajeResultado pesar(Long sedeId, Usuario pesador, Long pedidoId, int pesoRealGr) {
        Pedido pedido = pedidoRepository.findByIdAndSedeId(pedidoId, sedeId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado en esta sede."));
        if (pedido.getEstado() != EstadoPedido.PICKEADO) {
            throw new IllegalArgumentException("Solo se pesan pedidos con picking completo (PICKEADO).");
        }
        if (pesajeRepository.findByPedidoId(pedidoId).isPresent()) {
            throw new IllegalArgumentException("El pedido ya fue pesado.");
        }
        int esperado = pesoEsperado(pedido);
        int diferencia = Math.abs(pesoRealGr - esperado);
        double tolerancia = esperado * toleranciaPct / 100.0;
        String resultado = diferencia <= tolerancia ? "OK" : "DIFERENCIA";

        Pesaje pesaje = new Pesaje();
        pesaje.setSede(pedido.getSede());
        pesaje.setPedido(pedido);
        pesaje.setPesoEsperadoGr(esperado);
        pesaje.setPesoRealGr(pesoRealGr);
        pesaje.setResultado(resultado);
        pesaje.setPesador(pesador);
        pesajeRepository.save(pesaje);

        pedido.setEstado(EstadoPedido.PESADO);
        pedidoRepository.save(pedido);

        auditoriaService.pesaje(pesador, pedido, pesoRealGr, resultado);
        return new PesajeResultado(pedidoId, esperado, pesoRealGr, diferencia, resultado);
    }

    @Transactional(readOnly = true)
    public List<IncompletoResponse> incompletos(Long sedeId) {
        return pedidoRepository.findBySedeIdAndEstadoOrderByCreadoEnDesc(sedeId, EstadoPedido.INCOMPLETO).stream()
                .map(this::toIncompleto)
                .toList();
    }

    // ---------------------------------------------------------------- Helpers

    /** Σ(peso_producto × cantidad_pickeada) + peso de la caja (gramos). */
    private int pesoEsperado(Pedido pedido) {
        int total = 0;
        for (PedidoDetalle d : pedido.getDetalles()) {
            Integer peso = d.getProducto().getPesoGr();
            if (peso != null) {
                total += peso * d.getCantidadPickeada();
            }
        }
        if (pedido.getCaja() != null && pedido.getCaja().getPesoGr() != null) {
            total += pedido.getCaja().getPesoGr();
        }
        return total;
    }

    private IncompletoResponse toIncompleto(Pedido pedido) {
        List<IncompletoFaltante> faltantes = pedido.getDetalles().stream()
                .filter(d -> d.getCantidadPickeada() < d.getCantidad())
                .map(d -> new IncompletoFaltante(
                        d.getProducto().getCodigoBarras(), d.getProducto().getNombre(),
                        d.getCantidad(), d.getCantidadPickeada(),
                        d.getCantidad() - d.getCantidadPickeada()))
                .toList();
        return new IncompletoResponse(
                pedido.getId(), pedido.getNumeroFactura(), pedido.getCliente(),
                pedido.getPickeador() == null ? null : pedido.getPickeador().getNombreCompleto(),
                faltantes);
    }
}
