package com.picku.repository;

import com.picku.domain.Caja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CajaRepository extends JpaRepository<Caja, Long> {

    List<Caja> findByEmpresaIdOrderByVolumenCm3(Long empresaId);

    boolean existsByEmpresaIdAndNombreIgnoreCase(Long empresaId, String nombre);

    Optional<Caja> findByIdAndEmpresaId(Long id, Long empresaId);
}
