package com.picku.service;

import com.picku.domain.Empresa;
import com.picku.domain.Sede;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.SedeRepository;
import com.picku.web.dto.SedeRequest;
import com.picku.web.dto.SedeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD de sedes acotado a la empresa del solicitante (multisede). */
@Service
public class SedeService {

    private final SedeRepository sedeRepository;
    private final EmpresaRepository empresaRepository;

    public SedeService(SedeRepository sedeRepository, EmpresaRepository empresaRepository) {
        this.sedeRepository = sedeRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public List<SedeResponse> listar(Long empresaId) {
        return sedeRepository.findByEmpresaIdOrderByNombre(empresaId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public SedeResponse crear(Long empresaId, SedeRequest req) {
        if (sedeRepository.existsByEmpresaIdAndNombreIgnoreCase(empresaId, req.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe una sede con ese nombre.");
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new IllegalStateException("Empresa no encontrada."));
        Sede sede = new Sede();
        sede.setEmpresa(empresa);
        sede.setNombre(req.nombre().trim());
        sede.setActivo(req.activo());
        sedeRepository.save(sede);
        return toResponse(sede);
    }

    @Transactional
    public SedeResponse actualizar(Long empresaId, Long id, SedeRequest req) {
        Sede sede = sedeRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Sede no encontrada."));
        String nuevo = req.nombre().trim();
        if (!sede.getNombre().equalsIgnoreCase(nuevo)
                && sedeRepository.existsByEmpresaIdAndNombreIgnoreCase(empresaId, nuevo)) {
            throw new IllegalArgumentException("Ya existe una sede con ese nombre.");
        }
        sede.setNombre(nuevo);
        sede.setActivo(req.activo());
        sedeRepository.save(sede);
        return toResponse(sede);
    }

    private SedeResponse toResponse(Sede s) {
        return new SedeResponse(s.getId(), s.getEmpresa().getId(), s.getNombre(), s.isActivo());
    }
}
