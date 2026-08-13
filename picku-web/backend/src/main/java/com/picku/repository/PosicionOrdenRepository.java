package com.picku.repository;

import com.picku.domain.PosicionOrden;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PosicionOrdenRepository extends JpaRepository<PosicionOrden, Long> {

    List<PosicionOrden> findByLineaSacadoId(Long lineaSacadoId);

    /** Todas las posiciones (gavetas) de una orden. */
    List<PosicionOrden> findByPedidoId(Long pedidoId);

    /** Cualquiera de las posiciones de la orden (para ubicar su línea). */
    Optional<PosicionOrden> findFirstByPedidoId(Long pedidoId);

    Optional<PosicionOrden> findByLineaSacadoIdAndNumeroPosicion(Long lineaSacadoId, int numeroPosicion);

    boolean existsByLineaSacadoIdAndNumeroPosicion(Long lineaSacadoId, int numeroPosicion);
}
