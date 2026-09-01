package com.picku.service;

import com.picku.domain.Linea;
import com.picku.domain.Sede;
import com.picku.domain.TipoLinea;
import com.picku.repository.LineaRepository;
import com.picku.repository.PosicionRepository;
import com.picku.repository.SedeRepository;
import com.picku.web.dto.LineaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Líneas de una sede: una BASE (numero 1) + espejos idénticos por herencia.
 * "¿cuántas líneas?" crea o ajusta la cantidad (agrega/quita espejos); nunca
 * toca la base ni sus posiciones/matrícula.
 */
@Service
public class LineaService {

    private final LineaRepository lineaRepository;
    private final PosicionRepository posicionRepository;
    private final SedeRepository sedeRepository;
    private final LineaCodigosPdfService pdfService;

    public LineaService(LineaRepository lineaRepository,
                        PosicionRepository posicionRepository,
                        SedeRepository sedeRepository,
                        LineaCodigosPdfService pdfService) {
        this.lineaRepository = lineaRepository;
        this.posicionRepository = posicionRepository;
        this.sedeRepository = sedeRepository;
        this.pdfService = pdfService;
    }

    @Transactional(readOnly = true)
    public List<LineaResponse> listar(Long sedeId) {
        List<Linea> lineas = lineaRepository.findBySedeIdOrderByNumero(sedeId);
        long posiciones = lineas.stream()
                .filter(l -> l.getTipo() == TipoLinea.BASE)
                .findFirst()
                .map(b -> posicionRepository.countByLineaId(b.getId()))
                .orElse(0L);
        return lineas.stream().map(l -> toResponse(l, posiciones)).toList();
    }

    @Transactional
    public List<LineaResponse> generar(Long sedeId, int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("Debe haber al menos 1 línea.");
        }
        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalStateException("Sede no encontrada."));
        Long empresaId = sede.getEmpresa().getId();

        List<Linea> existentes = lineaRepository.findBySedeIdOrderByNumero(sedeId);
        if (existentes.isEmpty()) {
            Linea base = crear(sede, empresaId, 1, TipoLinea.BASE, null);
            for (int i = 2; i <= cantidad; i++) {
                crear(sede, empresaId, i, TipoLinea.ESPEJO, base);
            }
        } else {
            Linea base = existentes.stream()
                    .filter(l -> l.getTipo() == TipoLinea.BASE)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("La sede no tiene línea base."));
            int actual = existentes.size();
            if (cantidad > actual) {
                for (int i = actual + 1; i <= cantidad; i++) {
                    crear(sede, empresaId, i, TipoLinea.ESPEJO, base);
                }
            } else if (cantidad < actual) {
                List<Linea> sobran = existentes.stream()
                        .filter(l -> l.getNumero() > cantidad)   // solo espejos (base = numero 1)
                        .toList();
                lineaRepository.deleteAll(sobran);
            }
        }
        return listar(sedeId);
    }

    private Linea crear(Sede sede, Long empresaId, int numero, TipoLinea tipo, Linea base) {
        Linea l = new Linea();
        l.setSede(sede);
        l.setNumero(numero);
        l.setTipo(tipo);
        l.setLineaBase(base);
        l.setCodigoBarras("LIN-" + empresaId + "-" + sede.getId() + "-" + numero);
        return lineaRepository.save(l);
    }

    private LineaResponse toResponse(Linea l, long totalPosiciones) {
        boolean esBase = l.getTipo() == TipoLinea.BASE;
        return new LineaResponse(
                l.getId(), l.getNumero(), l.getTipo().name(), esBase,
                l.getLineaBase() == null ? null : l.getLineaBase().getId(),
                l.getCodigoBarras(), l.isActivo(), totalPosiciones);
    }

    /** Lista de códigos de barras (base + espejos) para impresión/etiquetado. */
    @Transactional(readOnly = true)
    public List<String> codigos(Long sedeId) {
        List<String> out = new ArrayList<>();
        for (Linea l : lineaRepository.findBySedeIdOrderByNumero(sedeId)) {
            out.add(l.getCodigoBarras());
        }
        return out;
    }

    /** PDF imprimible con el código de barras (Code128) de cada línea de la sede. */
    @Transactional(readOnly = true)
    public byte[] pdfCodigos(Long sedeId) {
        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalStateException("Sede no encontrada."));
        List<Linea> lineas = lineaRepository.findBySedeIdOrderByNumero(sedeId);
        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("La sede no tiene líneas. Genera las líneas primero.");
        }
        String titulo = sede.getEmpresa().getNombre() + " · " + sede.getNombre();
        return pdfService.generar(titulo, lineas);
    }
}
