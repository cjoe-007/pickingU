package com.picku.service;

import com.picku.domain.Auditoria;
import com.picku.domain.Ola;
import com.picku.domain.Pedido;
import com.picku.domain.Perfil;
import com.picku.domain.Sede;
import com.picku.domain.Usuario;
import com.picku.repository.AuditoriaRepository;
import com.picku.web.dto.AuditoriaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Trazabilidad: registra acciones y las lista por empresa (acotando por sede/acción). */
@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    // --------------------------------------------------------- Registro

    public void importacion(Usuario actor, Sede sede, int importados, int errores) {
        Auditoria a = base(actor, "IMPORTACION");
        a.setSedeId(sede.getId());
        a.setResultado(importados + " importadas, " + errores + " con error");
        auditoriaRepository.save(a);
    }

    public void tomaFactura(Usuario actor, Pedido pedido, Long lineaId) {
        Auditoria a = pedidoBase(actor, "TOMA_FACTURA", pedido);
        a.setLineaId(lineaId);
        a.setEstadoNuevo(pedido.getEstado().name());
        auditoriaRepository.save(a);
    }

    public void pick(Usuario actor, Pedido pedido, Long lineaId, String productoNombre) {
        Auditoria a = pedidoBase(actor, "PICK", pedido);
        a.setLineaId(lineaId);
        a.setEstadoNuevo(pedido.getEstado().name());
        a.setResultado(productoNombre);
        auditoriaRepository.save(a);
    }

    public void faltante(Usuario actor, Pedido pedido, Long lineaId, String faltanteTexto) {
        Auditoria a = pedidoBase(actor, "FALTANTE", pedido);
        a.setLineaId(lineaId);
        a.setEstadoNuevo(pedido.getEstado().name());
        a.setFaltantes(faltanteTexto);
        auditoriaRepository.save(a);
    }

    public void deshacer(Usuario actor, Pedido pedido, String productoNombre) {
        Auditoria a = pedidoBase(actor, "DESHACER", pedido);
        a.setEstadoNuevo(pedido.getEstado().name());
        a.setResultado(productoNombre);
        auditoriaRepository.save(a);
    }

    public void olaCerrada(Usuario actor, Ola ola) {
        Auditoria a = base(actor, "OLA_CERRADA");
        a.setSedeId(ola.getSede().getId());
        a.setResultado("Ola " + ola.getCodigo() + " cerrada automáticamente");
        auditoriaRepository.save(a);
    }

    public void olaReabierta(Usuario actor, Ola ola, int pedidosReiniciados) {
        Auditoria a = base(actor, "OLA_REABIERTA");
        a.setSedeId(ola.getSede().getId());
        a.setResultado("Ola " + ola.getCodigo() + " reabierta; " + pedidosReiniciados + " factura(s) a repickear");
        auditoriaRepository.save(a);
    }

    public void pesaje(Usuario actor, Pedido pedido, int pesoReal, String resultado) {
        Auditoria a = pedidoBase(actor, "PESAJE", pedido);
        a.setEstadoNuevo(pedido.getEstado().name());
        a.setPeso(pesoReal);
        a.setResultado(resultado);
        a.setPesador(actor.getNombreCompleto());
        auditoriaRepository.save(a);
    }

    // --------------------------------------------------------- Consulta

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listar(Long empresaId, Long sedeId, String accion) {
        List<Auditoria> filas = (sedeId != null)
                ? auditoriaRepository.findTop500ByEmpresaIdAndSedeIdOrderByFechaDesc(empresaId, sedeId)
                : auditoriaRepository.findTop500ByEmpresaIdOrderByFechaDesc(empresaId);
        return filas.stream()
                .filter(a -> accion == null || accion.isBlank() || a.getAccion().equalsIgnoreCase(accion))
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------------- Helpers

    private Auditoria base(Usuario actor, String accion) {
        Auditoria a = new Auditoria();
        a.setEmpresaId(actor.getEmpresa() == null ? null : actor.getEmpresa().getId());
        a.setUsuarioId(actor.getId());
        a.setUsuarioNombre(actor.getNombreCompleto());
        a.setRol(rol(actor));
        a.setAccion(accion);
        return a;
    }

    private Auditoria pedidoBase(Usuario actor, String accion, Pedido pedido) {
        Auditoria a = base(actor, accion);
        a.setSedeId(pedido.getSede().getId());
        a.setPedidoId(pedido.getId());
        a.setNumeroFactura(pedido.getNumeroFactura());
        if (pedido.getPickeador() != null) {
            a.setPickeador(pedido.getPickeador().getNombreCompleto());
        }
        return a;
    }

    private String rol(Usuario actor) {
        return actor.getPerfiles().stream()
                .map(Perfil::getCodigo)
                .sorted()
                .findFirst()
                .orElse(null);
    }

    private AuditoriaResponse toResponse(Auditoria a) {
        return new AuditoriaResponse(
                a.getId(), a.getFecha() == null ? null : a.getFecha().toString(),
                a.getSedeId(), a.getLineaId(), a.getUsuarioNombre(), a.getRol(),
                a.getNumeroFactura(), a.getAccion(), a.getEstadoAnterior(), a.getEstadoNuevo(),
                a.getPickeador(), a.getPesador(), a.getFaltantes(), a.getPeso(), a.getResultado());
    }
}
