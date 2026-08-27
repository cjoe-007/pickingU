package com.picku.web;

import com.picku.security.SedeActual;
import com.picku.service.PosicionService;
import com.picku.web.dto.CantidadRequest;
import com.picku.web.dto.PosicionResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Posiciones de la línea base de la sede actual. */
@RestController
@RequestMapping("/api/config/posiciones")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR','PESADOR')")
public class PosicionController {

    private final PosicionService posicionService;
    private final SedeActual sedeActual;

    public PosicionController(PosicionService posicionService, SedeActual sedeActual) {
        this.posicionService = posicionService;
        this.sedeActual = sedeActual;
    }

    @GetMapping
    public List<PosicionResponse> listar(Authentication auth, HttpServletRequest request) {
        return posicionService.listar(sedeActual.idRequerida(auth, request));
    }

    @PostMapping("/generar")
    public List<PosicionResponse> generar(@Valid @RequestBody CantidadRequest req,
                                          Authentication auth, HttpServletRequest request) {
        return posicionService.generar(sedeActual.idRequerida(auth, request), req.cantidad());
    }
}
