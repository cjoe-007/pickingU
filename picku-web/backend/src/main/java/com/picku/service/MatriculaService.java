package com.picku.service;

import com.picku.domain.Linea;
import com.picku.domain.Matricula;
import com.picku.domain.Posicion;
import com.picku.domain.Producto;
import com.picku.domain.TipoLinea;
import com.picku.domain.TipoProducto;
import com.picku.repository.LineaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.PosicionRepository;
import com.picku.repository.ProductoRepository;
import com.picku.web.dto.MatriculaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Matriculación sobre la línea BASE de la sede (heredada por los espejos). */
@Service
public class MatriculaService {

    private final LineaRepository lineaRepository;
    private final PosicionRepository posicionRepository;
    private final ProductoRepository productoRepository;
    private final MatriculaRepository matriculaRepository;

    public MatriculaService(LineaRepository lineaRepository,
                            PosicionRepository posicionRepository,
                            ProductoRepository productoRepository,
                            MatriculaRepository matriculaRepository) {
        this.lineaRepository = lineaRepository;
        this.posicionRepository = posicionRepository;
        this.productoRepository = productoRepository;
        this.matriculaRepository = matriculaRepository;
    }

    private Linea base(Long sedeId) {
        return lineaRepository.findBySedeIdAndTipo(sedeId, TipoLinea.BASE)
                .orElseThrow(() -> new IllegalArgumentException("Primero genera las líneas de la sede."));
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listar(Long sedeId) {
        Linea base = base(sedeId);
        return matriculaRepository.findByPosicionLineaIdOrderByPosicionNumero(base.getId()).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public MatriculaResponse matricular(Long sedeId, Long posicionId, Long productoId) {
        Linea base = base(sedeId);
        Long empresaId = base.getSede().getEmpresa().getId();

        Posicion posicion = posicionRepository.findByIdAndLineaId(posicionId, base.getId())
                .orElseThrow(() -> new IllegalArgumentException("Posición no encontrada en esta sede."));
        Producto producto = productoRepository.findByIdAndEmpresaId(productoId, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        if (producto.getTipo() == TipoProducto.EMPAQUE) {
            throw new IllegalArgumentException("No se matriculan cajas (EMPAQUE) en posiciones.");
        }
        // Un producto vive en UNA sola posición de la sede.
        Matricula previa = matriculaRepository
                .findByPosicionLineaIdAndProductoId(base.getId(), productoId).orElse(null);
        if (previa != null && !previa.getPosicion().getId().equals(posicionId)) {
            throw new IllegalArgumentException(
                    "El producto ya está matriculado en la posición " + previa.getPosicion().getNumero()
                            + ". Quítala primero para moverlo.");
        }

        Matricula m = matriculaRepository.findByPosicionId(posicionId).orElseGet(Matricula::new);
        m.setPosicion(posicion);
        m.setProducto(producto);
        matriculaRepository.save(m);
        return toResponse(m);
    }

    @Transactional
    public void eliminar(Long sedeId, Long id) {
        Linea base = base(sedeId);
        Matricula m = matriculaRepository.findByIdAndPosicionLineaId(id, base.getId())
                .orElseThrow(() -> new IllegalArgumentException("Matrícula no encontrada en esta sede."));
        matriculaRepository.delete(m);
    }

    private MatriculaResponse toResponse(Matricula m) {
        Producto p = m.getProducto();
        return new MatriculaResponse(
                m.getId(), m.getPosicion().getId(), m.getPosicion().getNumero(),
                p.getId(), p.getNombre(), p.getCodigoBarras());
    }
}
