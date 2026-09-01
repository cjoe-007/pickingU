package com.picku.repository;

import com.picku.domain.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findByPosicionLineaIdOrderByPosicionNumero(Long lineaId);

    Optional<Matricula> findByPosicionId(Long posicionId);

    Optional<Matricula> findByPosicionLineaIdAndProductoId(Long lineaId, Long productoId);

    Optional<Matricula> findByIdAndPosicionLineaId(Long id, Long lineaId);

    boolean existsByProductoId(Long productoId);

    long countByPosicionLineaIdAndPosicionNumeroGreaterThan(Long lineaId, Integer numero);
}
