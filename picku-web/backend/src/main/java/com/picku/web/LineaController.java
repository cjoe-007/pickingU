package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.service.LineaService;
import com.picku.web.dto.GenerarRequest;
import com.picku.web.dto.LineaResponse;
import com.picku.web.dto.NumeroRequest;
import com.picku.web.dto.PosicionResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/config/lineas")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class LineaController {

    private final LineaService lineaService;
    private final EmpresaActual empresaActual;

    public LineaController(LineaService lineaService, EmpresaActual empresaActual) {
        this.lineaService = lineaService;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<LineaResponse> listar(Authentication auth) {
        return lineaService.listar(empresaActual.id(auth));
    }

    @PostMapping
    public LineaResponse crear(@Valid @RequestBody NumeroRequest req, Authentication auth) {
        return lineaService.crearLinea(empresaActual.id(auth), req.numero());
    }

    @PostMapping("/generar")
    public List<LineaResponse> generar(@Valid @RequestBody GenerarRequest req, Authentication auth) {
        return lineaService.generarLineas(empresaActual.id(auth), req.hasta());
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth) {
        lineaService.eliminarLinea(empresaActual.id(auth), id);
    }

    // ---------- Posiciones de la línea ----------
    @GetMapping("/{lineaId}/posiciones")
    public List<PosicionResponse> listarPosiciones(@PathVariable Long lineaId, Authentication auth) {
        return lineaService.listarPosiciones(empresaActual.id(auth), lineaId);
    }

    @PostMapping("/{lineaId}/posiciones")
    public PosicionResponse crearPosicion(@PathVariable Long lineaId,
                                          @Valid @RequestBody NumeroRequest req,
                                          Authentication auth) {
        return lineaService.crearPosicion(empresaActual.id(auth), lineaId, req.numero());
    }

    @PostMapping("/{lineaId}/posiciones/generar")
    public List<PosicionResponse> generarPosiciones(@PathVariable Long lineaId,
                                                    @Valid @RequestBody GenerarRequest req,
                                                    Authentication auth) {
        return lineaService.generarPosiciones(empresaActual.id(auth), lineaId, req.hasta());
    }

    @DeleteMapping("/posiciones/{posicionId}")
    public void eliminarPosicion(@PathVariable Long posicionId, Authentication auth) {
        lineaService.eliminarPosicion(empresaActual.id(auth), posicionId);
    }
}
