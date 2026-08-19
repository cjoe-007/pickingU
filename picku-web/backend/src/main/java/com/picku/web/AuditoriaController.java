package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.service.AuditoriaService;
import com.picku.web.dto.AuditoriaResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;
    private final EmpresaActual empresaActual;

    public AuditoriaController(AuditoriaService auditoriaService, EmpresaActual empresaActual) {
        this.auditoriaService = auditoriaService;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<AuditoriaResponse> listar(@RequestParam(required = false) String accion,
                                          @RequestParam(required = false) Long pedidoId,
                                          Authentication auth) {
        return auditoriaService.listar(empresaActual.id(auth), accion, pedidoId);
    }
}
