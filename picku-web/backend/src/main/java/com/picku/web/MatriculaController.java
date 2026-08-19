package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.service.MatriculaService;
import com.picku.web.dto.MatriculaRequest;
import com.picku.web.dto.MatriculaResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/config/matriculas")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final EmpresaActual empresaActual;

    public MatriculaController(MatriculaService matriculaService, EmpresaActual empresaActual) {
        this.matriculaService = matriculaService;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<MatriculaResponse> listar(@RequestParam Long lineaId, Authentication auth) {
        return matriculaService.listarPorLinea(empresaActual.id(auth), lineaId);
    }

    @PostMapping
    public MatriculaResponse asignar(@Valid @RequestBody MatriculaRequest req, Authentication auth) {
        return matriculaService.asignar(empresaActual.id(auth), req.posicionId(), req.productoId());
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth) {
        matriculaService.eliminar(empresaActual.id(auth), id);
    }
}
