package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.service.ProductoService;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.ProductoRequest;
import com.picku.web.dto.ProductoResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/config/productos")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class ProductoController {

    private final ProductoService productoService;
    private final EmpresaActual empresaActual;

    public ProductoController(ProductoService productoService, EmpresaActual empresaActual) {
        this.productoService = productoService;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<ProductoResponse> listar(Authentication auth) {
        return productoService.listar(empresaActual.id(auth));
    }

    @PostMapping
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req, Authentication auth) {
        return productoService.crear(empresaActual.id(auth), req);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id,
                                       @Valid @RequestBody ProductoRequest req,
                                       Authentication auth) {
        return productoService.actualizar(empresaActual.id(auth), id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth) {
        productoService.eliminar(empresaActual.id(auth), id);
    }

    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResultado importar(@RequestParam("file") MultipartFile file, Authentication auth) {
        return productoService.importar(empresaActual.id(auth), file);
    }
}
