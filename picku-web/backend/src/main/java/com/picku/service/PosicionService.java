package com.picku.service;

import com.picku.domain.Linea;
import com.picku.domain.Posicion;
import com.picku.domain.TipoLinea;
import com.picku.repository.LineaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.PosicionRepository;
import com.picku.web.dto.PosicionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Posiciones de la línea BASE de la sede (los espejos las heredan). */
@Service
public class PosicionService {

    private final LineaRepository lineaRepository;
    private final PosicionRepository posicionRepository;
    private final MatriculaRepository matriculaRepository;

    public PosicionService(LineaRepository lineaRepository,
                           PosicionRepository posicionRepository,
                           MatriculaRepository matriculaRepository) {
        this.lineaRepository = lineaRepository;
        this.posicionRepository = posicionRepository;
        this.matriculaRepository = matriculaRepository;
    }

    private Linea base(Long sedeId) {
        return lineaRepository.findBySedeIdAndTipo(sedeId, TipoLinea.BASE)
                .orElseThrow(() -> new IllegalArgumentException("Primero genera las líneas de la sede."));
    }

    @Transactional(readOnly = true)
    public List<PosicionResponse> listar(Long sedeId) {
        Linea base = base(sedeId);
        return posicionRepository.findByLineaIdOrderByNumero(base.getId()).stream()
                .map(p -> new PosicionResponse(p.getId(), p.getLinea().getId(), p.getNumero()))
                .toList();
    }

    @Transactional
    public List<PosicionResponse> generar(Long sedeId, int cantidad) {
        Linea base = base(sedeId);
        long actual = posicionRepository.countByLineaId(base.getId());
        if (cantidad > actual) {
            for (int i = (int) actual + 1; i <= cantidad; i++) {
                Posicion p = new Posicion();
                p.setLinea(base);
                p.setNumero(i);
                posicionRepository.save(p);
            }
        } else if (cantidad < actual) {
            long conMatricula = matriculaRepository
                    .countByPosicionLineaIdAndPosicionNumeroGreaterThan(base.getId(), cantidad);
            if (conMatricula > 0) {
                throw new IllegalArgumentException(
                        "Hay matrículas en posiciones que se eliminarían; quítalas primero.");
            }
            List<Posicion> sobran = posicionRepository.findByLineaIdOrderByNumero(base.getId()).stream()
                    .filter(p -> p.getNumero() > cantidad)
                    .toList();
            posicionRepository.deleteAll(sobran);
        }
        return listar(sedeId);
    }
}
