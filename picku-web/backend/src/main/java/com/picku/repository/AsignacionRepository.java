package com.picku.repository;

import com.picku.domain.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsignacionRepository extends JpaRepository<Asignacion, Long> {

    List<Asignacion> findByOlaId(Long olaId);

    List<Asignacion> findByPickeadorIdOrderByCreadoEnDesc(Long pickeadorId);

    Optional<Asignacion> findByPedidoId(Long pedidoId);

    Optional<Asignacion> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByPedidoId(Long pedidoId);
}
