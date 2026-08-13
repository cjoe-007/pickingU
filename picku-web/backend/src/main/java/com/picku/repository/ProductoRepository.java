package com.picku.repository;

import com.picku.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findBySku(String sku);

    Optional<Producto> findByCodigoBarras(String codigoBarras);
}
