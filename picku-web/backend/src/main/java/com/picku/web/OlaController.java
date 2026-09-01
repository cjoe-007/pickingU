package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.security.SedeActual;
import com.picku.service.OlaService;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.OlaCreateRequest;
import com.picku.web.dto.OlaDetailResponse;
import com.picku.web.dto.OlaResponse;
import com.picku.web.dto.ReabrirOlaRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Olas de la sede actual (header X-Sede-Id). */
@RestController
@RequestMapping("/api/olas")
@PreAuthorize("hasAnyRole('ADMIN','PESADOR')")
public class OlaController {

    private final OlaService olaService;
    private final SedeActual sedeActual;
    private final EmpresaActual empresaActual;

    public OlaController(OlaService olaService, SedeActual sedeActual, EmpresaActual empresaActual) {
        this.olaService = olaService;
        this.sedeActual = sedeActual;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<OlaResponse> listar(Authentication auth, HttpServletRequest request) {
        return olaService.listar(sedeActual.idRequerida(auth, request));
    }

    @PostMapping
    public OlaResponse crear(@RequestBody OlaCreateRequest req, Authentication auth, HttpServletRequest request) {
        return olaService.crear(sedeActual.idRequerida(auth, request), req.codigo());
    }

    @GetMapping("/{id}")
    public OlaDetailResponse detalle(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        return olaService.detalle(sedeActual.idRequerida(auth, request), id);
    }

    @PostMapping("/{id}/cerrar")
    public OlaResponse cerrar(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        return olaService.cerrar(sedeActual.idRequerida(auth, request), id);
    }

    @PostMapping("/{id}/importar")
    public ImportResultado importar(@PathVariable Long id, @RequestParam("file") MultipartFile file,
                                    Authentication auth, HttpServletRequest request) {
        return olaService.importar(sedeActual.idRequerida(auth, request), empresaActual.usuario(auth), id, file);
    }

    /** Reabrir una ola cerrada: exclusivo del ADMIN, con re-confirmación de contraseña. */
    @PostMapping("/{id}/reabrir")
    @PreAuthorize("hasRole('ADMIN')")
    public OlaResponse reabrir(@PathVariable Long id, @Valid @RequestBody ReabrirOlaRequest req,
                               Authentication auth, HttpServletRequest request) {
        return olaService.reabrir(sedeActual.idRequerida(auth, request), empresaActual.usuario(auth),
                id, req.password(), req.pedidoIds());
    }

    @GetMapping("/{id}/facturas.pdf")
    public ResponseEntity<byte[]> facturasPdf(@PathVariable Long id,
                                              @RequestParam(required = false) Integer cantidad,
                                              Authentication auth, HttpServletRequest request) {
        byte[] pdf = olaService.pdfFacturas(sedeActual.idRequerida(auth, request), id, cantidad);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"facturas-ola-" + id + ".pdf\"")
                .body(pdf);
    }
}
