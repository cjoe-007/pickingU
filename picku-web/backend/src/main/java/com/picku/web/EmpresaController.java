package com.picku.web;

import com.picku.service.EmpresaService;
import com.picku.web.dto.EmpresaCreateRequest;
import com.picku.web.dto.EmpresaResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Gestión de empresas: exclusiva del SUPER_ADMIN. */
@RestController
@RequestMapping("/api/empresas")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping
    public List<EmpresaResponse> listar() {
        return empresaService.listar();
    }

    @PostMapping
    public EmpresaResponse crear(@Valid @RequestBody EmpresaCreateRequest req) {
        return empresaService.crear(req);
    }

    @PostMapping("/{id}/activar")
    public EmpresaResponse activar(@PathVariable Long id) {
        return empresaService.cambiarActivo(id, true);
    }

    @PostMapping("/{id}/desactivar")
    public EmpresaResponse desactivar(@PathVariable Long id) {
        return empresaService.cambiarActivo(id, false);
    }
}
