package com.picku.service;

import com.picku.domain.Matricula;
import com.picku.domain.Posicion;
import com.picku.domain.Producto;
import com.picku.repository.*;
import com.picku.web.dto.MatriculaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Matriculación: asigna un producto a una posición (ubicación física). */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final PosicionRepository posicionRepository;
    private final ProductoRepository productoRepository;
    private final LineaRepository lineaRepository;
    private final EmpresaRepository empresaRepository;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            PosicionRepository posicionRepository,
                            ProductoRepository productoRepository,
                            LineaRepository lineaRepository,
                            EmpresaRepository empresaRepository) {
        this.matriculaRepository = matriculaRepository;
        this.posicionRepository = posicionRepository;
        this.productoRepository = productoRepository;
        this.lineaRepository = lineaRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listarPorLinea(Long empresaId, Long lineaId) {
        lineaRepository.findByIdAndEmpresaId(lineaId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        return matriculaRepository.findByPosicion_Linea_IdOrderByPosicion_Numero(lineaId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public MatriculaResponse asignar(Long empresaId, Long posicionId, Long productoId) {
        Posicion pos = posicionRepository.findByIdAndEmpresaId(posicionId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Posición no encontrada."));
        Producto prod = productoRepository.findByIdAndEmpresaId(productoId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

        Matricula m = matriculaRepository.findByPosicionId(posicionId).orElseGet(() -> {
            Matricula nm = new Matricula();
            nm.setEmpresa(empresaRepository.getReferenceById(empresaId));
            nm.setPosicion(pos);
            return nm;
        });
        m.setProducto(prod);
        matriculaRepository.save(m);
        return toResponse(m);
    }

    @Transactional
    public void eliminar(Long empresaId, Long id) {
        Matricula m = matriculaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Matrícula no encontrada."));
        matriculaRepository.delete(m);
    }

    private MatriculaResponse toResponse(Matricula m) {
        Posicion pos = m.getPosicion();
        Producto prod = m.getProducto();
        return new MatriculaResponse(
                m.getId(), pos.getId(), pos.getNumero(),
                pos.getLinea().getId(), pos.getLinea().getNumero(),
                prod.getId(), prod.getNombre(), prod.getCodigoBarras());
    }
}
