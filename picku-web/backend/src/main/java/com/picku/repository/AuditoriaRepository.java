package com.picku.repository;

import com.picku.domain.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findTop500ByEmpresaIdOrderByFechaDesc(Long empresaId);

    List<Auditoria> findTop500ByEmpresaIdAndSedeIdOrderByFechaDesc(Long empresaId, Long sedeId);
}
