package com.picku.repository;

import com.picku.domain.Linea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LineaRepository extends JpaRepository<Linea, Long> {

    List<Linea> findByEmpresaIdOrderByNumero(Long empresaId);

    boolean existsByEmpresaIdAndNumero(Long empresaId, int numero);

    Optional<Linea> findByIdAndEmpresaId(Long id, Long empresaId);
}
