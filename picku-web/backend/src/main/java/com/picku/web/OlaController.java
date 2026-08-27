package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.security.SedeActual;
import com.picku.service.OlaService;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.OlaCreateRequest;
import com.picku.web.dto.OlaDetailResponse;
import com.picku.web.dto.OlaResponse;
import jakarta.servlet.http.HttpServletRequest;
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
}
