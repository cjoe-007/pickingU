package com.picku.web;

import com.picku.security.EmpresaActual;
import com.picku.security.SedeActual;
import com.picku.service.PesajeService;
import com.picku.web.dto.IncompletoResponse;
import com.picku.web.dto.PesajePendienteResponse;
import com.picku.web.dto.PesajeResultado;
import com.picku.web.dto.PesarRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Pesaje de la sede actual (header X-Sede-Id). */
@RestController
@RequestMapping("/api/pesaje")
@PreAuthorize("hasAnyRole('ADMIN','PESADOR')")
public class PesajeController {

    private final PesajeService pesajeService;
    private final SedeActual sedeActual;
    private final EmpresaActual empresaActual;

    public PesajeController(PesajeService pesajeService, SedeActual sedeActual, EmpresaActual empresaActual) {
        this.pesajeService = pesajeService;
        this.sedeActual = sedeActual;
        this.empresaActual = empresaActual;
    }

    @GetMapping("/pendientes")
    public List<PesajePendienteResponse> pendientes(Authentication auth, HttpServletRequest request) {
        return pesajeService.pendientes(sedeActual.idRequerida(auth, request));
    }

    @GetMapping("/incompletos")
    public List<IncompletoResponse> incompletos(Authentication auth, HttpServletRequest request) {
        return pesajeService.incompletos(sedeActual.idRequerida(auth, request));
    }

    @PostMapping
    public PesajeResultado pesar(@Valid @RequestBody PesarRequest req, Authentication auth, HttpServletRequest request) {
        return pesajeService.pesar(sedeActual.idRequerida(auth, request),
                empresaActual.usuario(auth), req.pedidoId(), req.pesoRealGr());
    }
}
