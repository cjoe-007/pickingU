package com.picku.repository;

import com.picku.domain.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findByPosicion_Linea_IdOrderByPosicion_Numero(Long lineaId);

    Optional<Matricula> findByPosicionId(Long posicionId);

    List<Matricula> findByProductoId(Long productoId);

    Optional<Matricula> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByProductoId(Long productoId);
}
