package com.picku.web;

import com.picku.security.SedeActual;
import com.picku.service.LineaService;
import com.picku.web.dto.CantidadRequest;
import com.picku.web.dto.LineaResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Líneas de la sede actual (header X-Sede-Id). */
@RestController
@RequestMapping("/api/config/lineas")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR','PESADOR')")
public class LineaController {

    private final LineaService lineaService;
    private final SedeActual sedeActual;

    public LineaController(LineaService lineaService, SedeActual sedeActual) {
        this.lineaService = lineaService;
        this.sedeActual = sedeActual;
    }

    @GetMapping
    public List<LineaResponse> listar(Authentication auth, HttpServletRequest request) {
        return lineaService.listar(sedeActual.idRequerida(auth, request));
    }

    @PostMapping("/generar")
    public List<LineaResponse> generar(@Valid @RequestBody CantidadRequest req,
                                       Authentication auth, HttpServletRequest request) {
        return lineaService.generar(sedeActual.idRequerida(auth, request), req.cantidad());
    }

    @GetMapping("/codigos")
    public List<String> codigos(Authentication auth, HttpServletRequest request) {
        return lineaService.codigos(sedeActual.idRequerida(auth, request));
    }

    @GetMapping("/codigos.pdf")
    public ResponseEntity<byte[]> codigosPdf(Authentication auth, HttpServletRequest request) {
        byte[] pdf = lineaService.pdfCodigos(sedeActual.idRequerida(auth, request));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"codigos-linea.pdf\"")
                .body(pdf);
    }
}
