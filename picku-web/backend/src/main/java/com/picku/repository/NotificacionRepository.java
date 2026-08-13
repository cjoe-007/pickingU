package com.picku.repository;

import com.picku.domain.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    List<Notificacion> findByUsuarioIdAndLeidaFalseOrderByCreadoEnDesc(Long usuarioId);

    long countByUsuarioIdAndLeidaFalse(Long usuarioId);
}
