package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.service.CajaService;
import com.picku.web.dto.CajaRequest;
import com.picku.web.dto.CajaResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/config/cajas")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class CajaController {

    private final CajaService cajaService;
    private final EmpresaActual empresaActual;

    public CajaController(CajaService cajaService, EmpresaActual empresaActual) {
        this.cajaService = cajaService;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<CajaResponse> listar(Authentication auth) {
        return cajaService.listar(empresaActual.id(auth));
    }

    @PostMapping
    public CajaResponse crear(@Valid @RequestBody CajaRequest req, Authentication auth) {
        return cajaService.crear(empresaActual.id(auth), req);
    }

    @PutMapping("/{id}")
    public CajaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CajaRequest req, Authentication auth) {
        return cajaService.actualizar(empresaActual.id(auth), id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth) {
        cajaService.eliminar(empresaActual.id(auth), id);
    }
}
