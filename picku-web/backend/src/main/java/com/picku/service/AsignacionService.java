package com.picku.service;

import com.picku.domain.LineaSacado;
import com.picku.domain.Usuario;
import com.picku.repository.LineaSacadoRepository;
import com.picku.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsignacionService {

    private final LineaSacadoRepository lineaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;

    public AsignacionService(LineaSacadoRepository lineaRepository,
                             UsuarioRepository usuarioRepository,
                             NotificacionService notificacionService) {
        this.lineaRepository = lineaRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionService = notificacionService;
    }

    /** Asigna un pesador a una línea y le genera una notificación. */
    @Transactional
    public void asignarPesador(Long olaId, Long lineaId, Long pesadorId) {
        LineaSacado linea = lineaRepository.findById(lineaId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        if (!linea.getOla().getId().equals(olaId)) {
            throw new IllegalArgumentException("La línea no pertenece a la ola.");
        }
        Usuario pesador = usuarioRepository.findById(pesadorId)
                .orElseThrow(() -> new IllegalArgumentException("Pesador no encontrado."));
        boolean esPesador = pesador.getPerfiles().stream()
                .anyMatch(p -> p.getCodigo().equals("PESADOR"));
        if (!esPesador) {
            throw new IllegalArgumentException("El usuario no tiene perfil PESADOR.");
        }

        linea.setPesador(pesador);
        lineaRepository.save(linea);

        notificacionService.crear(
                pesador,
                "ASIGNACION",
                "Nueva línea asignada",
                "Se te asignó la Línea " + linea.getNumero()
                        + " de la ola " + linea.getOla().getCodigo() + ".",
                linea.getId());
    }
}
