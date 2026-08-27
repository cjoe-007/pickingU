package com.picku.web;

import com.picku.security.SedeActual;
import com.picku.service.MatriculaService;
import com.picku.web.dto.MatriculaRequest;
import com.picku.web.dto.MatriculaResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Matriculación sobre la línea base de la sede actual. */
@RestController
@RequestMapping("/api/config/matriculas")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR','PESADOR')")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final SedeActual sedeActual;

    public MatriculaController(MatriculaService matriculaService, SedeActual sedeActual) {
        this.matriculaService = matriculaService;
        this.sedeActual = sedeActual;
    }

    @GetMapping
    public List<MatriculaResponse> listar(Authentication auth, HttpServletRequest request) {
        return matriculaService.listar(sedeActual.idRequerida(auth, request));
    }

    @PostMapping
    public MatriculaResponse matricular(@Valid @RequestBody MatriculaRequest req,
                                        Authentication auth, HttpServletRequest request) {
        return matriculaService.matricular(sedeActual.idRequerida(auth, request),
                req.posicionId(), req.productoId());
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        matriculaService.eliminar(sedeActual.idRequerida(auth, request), id);
    }
}
