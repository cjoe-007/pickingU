package com.picku.web;

import com.picku.domain.Empresa;
import com.picku.repository.EmpresaRepository;
import com.picku.web.dto.EmpresaCreateRequest;
import com.picku.web.dto.EmpresaResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empresas")
@PreAuthorize("hasRole('ADMIN')")
public class EmpresaController {

    private final EmpresaRepository empresaRepository;

    public EmpresaController(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @GetMapping
    public List<EmpresaResponse> listar() {
        return empresaRepository.findAll().stream()
                .map(e -> new EmpresaResponse(e.getId(), e.getNombre(), e.isActivo()))
                .toList();
    }

    @PostMapping
    public EmpresaResponse crear(@Valid @RequestBody EmpresaCreateRequest req) {
        if (empresaRepository.existsByNombreIgnoreCase(req.nombre())) {
            throw new IllegalArgumentException("Ya existe una empresa con ese nombre.");
        }
        Empresa e = new Empresa();
        e.setNombre(req.nombre());
        empresaRepository.save(e);
        return new EmpresaResponse(e.getId(), e.getNombre(), e.isActivo());
    }
}
