package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.service.SedeService;
import com.picku.web.dto.SedeRequest;
import com.picku.web.dto.SedeResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Sedes de la empresa del solicitante. La lectura la usan los roles que eligen
 * sede (ADMIN/PESADOR); la escritura es del ADMIN.
 */
@RestController
@RequestMapping("/api/sedes")
public class SedeController {

    private final SedeService sedeService;
    private final EmpresaActual empresaActual;

    public SedeController(SedeService sedeService, EmpresaActual empresaActual) {
        this.sedeService = sedeService;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PESADOR','MATRICULADOR','PICKEADOR')")
    public List<SedeResponse> listar(Authentication auth) {
        return sedeService.listar(empresaActual.id(auth));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public SedeResponse crear(@Valid @RequestBody SedeRequest req, Authentication auth) {
        return sedeService.crear(empresaActual.id(auth), req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SedeResponse actualizar(@PathVariable Long id,
                                   @Valid @RequestBody SedeRequest req,
                                   Authentication auth) {
        return sedeService.actualizar(empresaActual.id(auth), id, req);
    }
}
