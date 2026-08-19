package com.picku.repository;

import com.picku.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByEmpresaIdOrderByNombre(Long empresaId);

    boolean existsByEmpresaIdAndCodigoBarras(Long empresaId, String codigoBarras);

    Optional<Producto> findByEmpresaIdAndCodigoBarras(Long empresaId, String codigoBarras);

    Optional<Producto> findByIdAndEmpresaId(Long id, Long empresaId);
}
