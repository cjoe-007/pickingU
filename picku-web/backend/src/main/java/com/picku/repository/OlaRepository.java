package com.picku.repository;

import com.picku.domain.Ola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OlaRepository extends JpaRepository<Ola, Long> {

    List<Ola> findByEmpresaIdOrderByCreadoEnDesc(Long empresaId);

    Optional<Ola> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByEmpresaIdAndCodigo(Long empresaId, String codigo);
}
