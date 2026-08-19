package com.picku.service;

import com.picku.domain.Caja;
import com.picku.repository.CajaRepository;
import com.picku.repository.EmpresaRepository;
import com.picku.web.dto.CajaRequest;
import com.picku.web.dto.CajaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** CRUD de cajas. Volumen (cm³) = largo × ancho × alto. */
@Service
public class CajaService {

    private final CajaRepository cajaRepository;
    private final EmpresaRepository empresaRepository;

    public CajaService(CajaRepository cajaRepository, EmpresaRepository empresaRepository) {
        this.cajaRepository = cajaRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public List<CajaResponse> listar(Long empresaId) {
        return cajaRepository.findByEmpresaIdOrderByVolumenCm3(empresaId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public CajaResponse crear(Long empresaId, CajaRequest req) {
        if (cajaRepository.existsByEmpresaIdAndNombreIgnoreCase(empresaId, req.nombre())) {
            throw new IllegalArgumentException("Ya existe una caja con ese nombre.");
        }
        Caja c = new Caja();
        c.setEmpresa(empresaRepository.getReferenceById(empresaId));
        aplicar(c, req);
        cajaRepository.save(c);
        return toResponse(c);
    }

    @Transactional
    public CajaResponse actualizar(Long empresaId, Long id, CajaRequest req) {
        Caja c = cajaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Caja no encontrada."));
        aplicar(c, req);
        cajaRepository.save(c);
        return toResponse(c);
    }

    @Transactional
    public void eliminar(Long empresaId, Long id) {
        Caja c = cajaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Caja no encontrada."));
        cajaRepository.delete(c);
    }

    private void aplicar(Caja c, CajaRequest req) {
        c.setNombre(req.nombre());
        c.setLargoCm(req.largoCm());
        c.setAnchoCm(req.anchoCm());
        c.setAltoCm(req.altoCm());
        c.setVolumenCm3(volumen(req.largoCm(), req.anchoCm(), req.altoCm()));
    }

    private static BigDecimal volumen(BigDecimal largo, BigDecimal ancho, BigDecimal alto) {
        return largo.multiply(ancho).multiply(alto);
    }

    private CajaResponse toResponse(Caja c) {
        return new CajaResponse(c.getId(), c.getNombre(), c.getLargoCm(), c.getAnchoCm(),
                c.getAltoCm(), c.getVolumenCm3(), c.isActivo());
    }
}
