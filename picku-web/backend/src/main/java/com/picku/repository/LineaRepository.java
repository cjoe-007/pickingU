package com.picku.repository;

import com.picku.domain.Linea;
import com.picku.domain.TipoLinea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LineaRepository extends JpaRepository<Linea, Long> {

    List<Linea> findBySedeIdOrderByNumero(Long sedeId);

    Optional<Linea> findBySedeIdAndTipo(Long sedeId, TipoLinea tipo);   // la base de la sede

    Optional<Linea> findByIdAndSedeId(Long id, Long sedeId);

    Optional<Linea> findByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarras(String codigoBarras);

    long countBySedeId(Long sedeId);
}
