package com.picku.repository;

import com.picku.domain.LineaSacado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineaSacadoRepository extends JpaRepository<LineaSacado, Long> {

    List<LineaSacado> findByOlaIdOrderByNumero(Long olaId);

    List<LineaSacado> findByPesadorIdOrderByNumero(Long pesadorId);

    boolean existsByOlaIdAndNumero(Long olaId, int numero);
}
