package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.security.EmpresaActual;
import com.picku.service.PickeadorService;
import com.picku.web.dto.DeshacerRequest;
import com.picku.web.dto.FacturaScanRequest;
import com.picku.web.dto.FaltanteRequest;
import com.picku.web.dto.LineaScanRequest;
import com.picku.web.dto.LineaScanResponse;
import com.picku.web.dto.PickRequest;
import com.picku.web.dto.PickResultado;
import com.picku.web.dto.WizardResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Picking por escaneo. La sede se determina al escanear la línea (no usa X-Sede-Id).
 */
@RestController
@RequestMapping("/api/pickeador")
@PreAuthorize("hasAnyRole('PICKEADOR','ADMIN')")
public class PickeadorController {

    private final PickeadorService pickeadorService;
    private final EmpresaActual empresaActual;

    public PickeadorController(PickeadorService pickeadorService, EmpresaActual empresaActual) {
        this.pickeadorService = pickeadorService;
        this.empresaActual = empresaActual;
    }

    @PostMapping("/linea")
    public LineaScanResponse escanearLinea(@Valid @RequestBody LineaScanRequest req, Authentication auth) {
        return pickeadorService.escanearLinea(pickeador(auth), req.codigo());
    }

    @PostMapping("/factura")
    public WizardResponse escanearFactura(@Valid @RequestBody FacturaScanRequest req, Authentication auth) {
        return pickeadorService.escanearFactura(pickeador(auth), req.lineaCodigo(), req.numeroFactura());
    }

    @GetMapping("/pedido/{id}")
    public WizardResponse items(@PathVariable Long id, Authentication auth) {
        return pickeadorService.items(pickeador(auth), id);
    }

    @PostMapping("/pick")
    public PickResultado pick(@Valid @RequestBody PickRequest req, Authentication auth) {
        return pickeadorService.pick(pickeador(auth), req.pedidoId(), req.codigoBarras());
    }

    @PostMapping("/faltante")
    public PickResultado faltante(@Valid @RequestBody FaltanteRequest req, Authentication auth) {
        return pickeadorService.faltante(pickeador(auth), req.pedidoDetalleId(), req.cantidadEncontrada());
    }

    @PostMapping("/deshacer")
    public PickResultado deshacer(@Valid @RequestBody DeshacerRequest req, Authentication auth) {
        return pickeadorService.deshacer(pickeador(auth), req.pedidoDetalleId());
    }

    private Usuario pickeador(Authentication auth) {
        return empresaActual.usuario(auth);
    }
}
