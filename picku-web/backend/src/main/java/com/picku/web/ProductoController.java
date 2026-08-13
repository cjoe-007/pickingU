package com.picku.web;

import com.picku.repository.ProductoRepository;
import com.picku.web.dto.ProductoResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoRepository productoRepository;

    public ProductoController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream()
                .map(p -> new ProductoResponse(p.getId(), p.getSku(),
                        p.getCodigoBarras(), p.getDescripcion(), p.getUnidadMedida()))
                .toList();
    }
}
