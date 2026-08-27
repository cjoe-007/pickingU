package com.picku.repository;

import com.picku.domain.Sede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SedeRepository extends JpaRepository<Sede, Long> {

    List<Sede> findByEmpresaIdOrderByNombre(Long empresaId);

    Optional<Sede> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByEmpresaIdAndNombreIgnoreCase(Long empresaId, String nombre);

    boolean existsByEmpresaId(Long empresaId);

    long countByEmpresaId(Long empresaId);
}
