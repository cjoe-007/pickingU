package com.picku.service;

import com.picku.domain.Notificacion;
import com.picku.domain.Usuario;
import com.picku.repository.NotificacionRepository;
import com.picku.web.dto.NotificacionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;

    public NotificacionService(NotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    /**
     * Crea una notificación en BD para el usuario. Punto único de envío:
     * aquí se enchufará FCM (push real) más adelante sin tocar a los llamadores.
     */
    @Transactional
    public Notificacion crear(Usuario usuario, String tipo, String titulo, String mensaje, Long referenciaId) {
        Notificacion n = new Notificacion();
        n.setUsuario(usuario);
        n.setTipo(tipo);
        n.setTitulo(titulo);
        n.setMensaje(mensaje);
        n.setReferenciaId(referenciaId);
        return notificacionRepository.save(n);
        // TODO(Fase FCM): pushService.enviar(usuario, titulo, mensaje, referenciaId);
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listar(Long usuarioId, boolean soloNoLeidas) {
        List<Notificacion> items = soloNoLeidas
                ? notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByCreadoEnDesc(usuarioId)
                : notificacionRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId);
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional
    public void marcarLeida(Long id, Long usuarioId) {
        Notificacion n = notificacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notificación no encontrada."));
        if (!n.getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("La notificación no es del usuario.");
        }
        n.setLeida(true);
        notificacionRepository.save(n);
    }

    private NotificacionResponse toResponse(Notificacion n) {
        return new NotificacionResponse(
                n.getId(), n.getTipo(), n.getTitulo(), n.getMensaje(),
                n.getReferenciaId(), n.isLeida(),
                n.getCreadoEn() != null ? n.getCreadoEn().toString() : null);
    }
}
