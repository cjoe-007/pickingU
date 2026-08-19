package com.picku.service;

import com.picku.domain.Linea;
import com.picku.domain.Posicion;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.LineaRepository;
import com.picku.repository.PosicionRepository;
import com.picku.web.dto.LineaResponse;
import com.picku.web.dto.PosicionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** CRUD de líneas y posiciones (acotado a la empresa). */
@Service
public class LineaService {

    private final LineaRepository lineaRepository;
    private final PosicionRepository posicionRepository;
    private final EmpresaRepository empresaRepository;

    public LineaService(LineaRepository lineaRepository,
                        PosicionRepository posicionRepository,
                        EmpresaRepository empresaRepository) {
        this.lineaRepository = lineaRepository;
        this.posicionRepository = posicionRepository;
        this.empresaRepository = empresaRepository;
    }

    // ---------- LÍNEAS ----------
    @Transactional(readOnly = true)
    public List<LineaResponse> listar(Long empresaId) {
        return lineaRepository.findByEmpresaIdOrderByNumero(empresaId).stream()
                .map(l -> new LineaResponse(l.getId(), l.getNumero(), l.isActivo(),
                        posicionRepository.findByLineaIdOrderByNumero(l.getId()).size()))
                .toList();
    }

    @Transactional
    public LineaResponse crearLinea(Long empresaId, int numero) {
        if (lineaRepository.existsByEmpresaIdAndNumero(empresaId, numero)) {
            throw new IllegalArgumentException("Ya existe la línea " + numero + ".");
        }
        Linea l = new Linea();
        l.setEmpresa(empresaRepository.getReferenceById(empresaId));
        l.setNumero(numero);
        lineaRepository.save(l);
        return new LineaResponse(l.getId(), l.getNumero(), l.isActivo(), 0);
    }

    @Transactional
    public List<LineaResponse> generarLineas(Long empresaId, int hasta) {
        Set<Integer> existentes = lineaRepository.findByEmpresaIdOrderByNumero(empresaId).stream()
                .map(Linea::getNumero).collect(Collectors.toSet());
        for (int i = 1; i <= hasta; i++) {
            if (!existentes.contains(i)) {
                Linea l = new Linea();
                l.setEmpresa(empresaRepository.getReferenceById(empresaId));
                l.setNumero(i);
                lineaRepository.save(l);
            }
        }
        return listar(empresaId);
    }

    @Transactional
    public void eliminarLinea(Long empresaId, Long id) {
        Linea l = lineaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
        lineaRepository.delete(l);   // posiciones y matrículas caen por ON DELETE CASCADE
    }

    // ---------- POSICIONES ----------
    @Transactional(readOnly = true)
    public List<PosicionResponse> listarPosiciones(Long empresaId, Long lineaId) {
        getLinea(empresaId, lineaId);
        return posicionRepository.findByLineaIdOrderByNumero(lineaId).stream()
                .map(p -> new PosicionResponse(p.getId(), lineaId, p.getNumero()))
                .toList();
    }

    @Transactional
    public PosicionResponse crearPosicion(Long empresaId, Long lineaId, int numero) {
        Linea linea = getLinea(empresaId, lineaId);
        if (posicionRepository.existsByLineaIdAndNumero(lineaId, numero)) {
            throw new IllegalArgumentException("Ya existe la posición " + numero + " en esa línea.");
        }
        Posicion p = new Posicion();
        p.setEmpresa(empresaRepository.getReferenceById(empresaId));
        p.setLinea(linea);
        p.setNumero(numero);
        posicionRepository.save(p);
        return new PosicionResponse(p.getId(), lineaId, p.getNumero());
    }

    @Transactional
    public List<PosicionResponse> generarPosiciones(Long empresaId, Long lineaId, int hasta) {
        Linea linea = getLinea(empresaId, lineaId);
        Set<Integer> existentes = posicionRepository.findByLineaIdOrderByNumero(lineaId).stream()
                .map(Posicion::getNumero).collect(Collectors.toSet());
        for (int i = 1; i <= hasta; i++) {
            if (!existentes.contains(i)) {
                Posicion p = new Posicion();
                p.setEmpresa(empresaRepository.getReferenceById(empresaId));
                p.setLinea(linea);
                p.setNumero(i);
                posicionRepository.save(p);
            }
        }
        return listarPosiciones(empresaId, lineaId);
    }

    @Transactional
    public void eliminarPosicion(Long empresaId, Long posicionId) {
        Posicion p = posicionRepository.findByIdAndEmpresaId(posicionId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Posición no encontrada."));
        posicionRepository.delete(p);
    }

    private Linea getLinea(Long empresaId, Long lineaId) {
        return lineaRepository.findByIdAndEmpresaId(lineaId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Línea no encontrada."));
    }
}
