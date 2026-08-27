package com.picku.repository;

import com.picku.domain.Producto;
import com.picku.domain.TipoProducto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByEmpresaIdOrderByNombre(Long empresaId);

    List<Producto> findByEmpresaIdAndTipoOrderByNombre(Long empresaId, TipoProducto tipo);

    Optional<Producto> findByIdAndEmpresaId(Long id, Long empresaId);

    Optional<Producto> findByEmpresaIdAndCodigoBarras(Long empresaId, String codigoBarras);

    boolean existsByEmpresaIdAndCodigoBarras(Long empresaId, String codigoBarras);
}
