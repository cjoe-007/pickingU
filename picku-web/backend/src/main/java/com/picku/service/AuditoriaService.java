package com.picku.service;

import com.picku.domain.Auditoria;
import com.picku.domain.Usuario;
import com.picku.repository.AuditoriaRepository;
import com.picku.repository.UsuarioRepository;
import com.picku.web.dto.AuditoriaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuditoriaService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** Registra un evento de trazabilidad (campos no aplicables = null). */
    @Transactional
    public void registrar(Long empresaId, Long usuarioId, String rol, Long pedidoId, String accion,
                          String estadoAnterior, String estadoNuevo, Long pickeadorId, Long pesadorId,
                          String faltantes, BigDecimal peso, String resultadoValidacion) {
        Auditoria a = new Auditoria();
        a.setEmpresaId(empresaId);
        a.setUsuarioId(usuarioId);
        a.setRol(rol);
        a.setPedidoId(pedidoId);
        a.setAccion(accion);
        a.setEstadoAnterior(estadoAnterior);
        a.setEstadoNuevo(estadoNuevo);
        a.setPickeadorId(pickeadorId);
        a.setPesadorId(pesadorId);
        a.setFaltantes(faltantes);
        a.setPeso(peso);
        a.setResultadoValidacion(resultadoValidacion);
        auditoriaRepository.save(a);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listar(Long empresaId, String accion, Long pedidoId) {
        List<Auditoria> filas = auditoriaRepository.findTop500ByEmpresaIdOrderByFechaDesc(empresaId).stream()
                .filter(a -> accion == null || accion.isBlank() || a.getAccion().equalsIgnoreCase(accion))
                .filter(a -> pedidoId == null || pedidoId.equals(a.getPedidoId()))
                .toList();

        Map<Long, String> nombres = usuarioRepository.findAllById(
                        filas.stream().map(Auditoria::getUsuarioId).filter(java.util.Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(Usuario::getId, Usuario::getNombreCompleto, (a, b) -> a));

        return filas.stream().map(a -> new AuditoriaResponse(
                a.getId(),
                a.getFecha() != null ? a.getFecha().format(FECHA) : null,
                a.getUsuarioId() != null ? nombres.getOrDefault(a.getUsuarioId(), "#" + a.getUsuarioId()) : null,
                a.getRol(), a.getPedidoId(), a.getAccion(),
                a.getEstadoAnterior(), a.getEstadoNuevo(), a.getFaltantes(), a.getPeso(), a.getResultadoValidacion()))
                .toList();
    }
}
