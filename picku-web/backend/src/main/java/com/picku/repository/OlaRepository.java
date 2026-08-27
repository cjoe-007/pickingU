package com.picku.repository;

import com.picku.domain.EstadoOla;
import com.picku.domain.Ola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OlaRepository extends JpaRepository<Ola, Long> {

    List<Ola> findBySedeIdOrderByCreadoEnDesc(Long sedeId);

    Optional<Ola> findByIdAndSedeId(Long id, Long sedeId);

    Optional<Ola> findFirstBySedeIdAndEstadoOrderByCreadoEnDesc(Long sedeId, EstadoOla estado);

    boolean existsBySedeIdAndCodigo(Long sedeId, String codigo);
}
