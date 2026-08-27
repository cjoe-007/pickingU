package com.picku.service;

import com.picku.domain.Producto;
import com.picku.domain.TipoProducto;
import com.picku.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;

/** Elige la caja (producto EMPAQUE) más pequeña cuyo volumen alcance el total. */
@Service
public class CajaCalculoService {

    private final ProductoRepository productoRepository;

    public CajaCalculoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    /** Caja más pequeña con volumen ≥ total; null si ninguna alcanza (o total nulo). */
    public Producto elegir(Long empresaId, BigDecimal volumenTotal) {
        if (volumenTotal == null) {
            return null;
        }
        return productoRepository.findByEmpresaIdAndTipoOrderByNombre(empresaId, TipoProducto.EMPAQUE).stream()
                .filter(c -> c.getVolumenCm3() != null)
                .filter(c -> c.getVolumenCm3().compareTo(volumenTotal) >= 0)
                .min(Comparator.comparing(Producto::getVolumenCm3))
                .orElse(null);
    }
}
