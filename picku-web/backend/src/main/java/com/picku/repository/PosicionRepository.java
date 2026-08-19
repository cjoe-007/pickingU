package com.picku.repository;

import com.picku.domain.Posicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PosicionRepository extends JpaRepository<Posicion, Long> {

    List<Posicion> findByLineaIdOrderByNumero(Long lineaId);

    boolean existsByLineaIdAndNumero(Long lineaId, int numero);

    Optional<Posicion> findByIdAndEmpresaId(Long id, Long empresaId);
}
