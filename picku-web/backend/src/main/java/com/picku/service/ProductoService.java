package com.picku.service;

import com.picku.domain.Producto;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.ProductoRepository;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.ProductoRequest;
import com.picku.web.dto.ProductoResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de productos + importación por Excel.
 * Volumen (cm³) = alto × ancho × largo.
 * Excel esperado (fila 1 = cabecera): CodigoBarras | Nombre | Peso | Alto | Ancho | Largo
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final MatriculaRepository matriculaRepository;
    private final EmpresaRepository empresaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           MatriculaRepository matriculaRepository,
                           EmpresaRepository empresaRepository) {
        this.productoRepository = productoRepository;
        this.matriculaRepository = matriculaRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long empresaId) {
        return productoRepository.findByEmpresaIdOrderByNombre(empresaId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public ProductoResponse crear(Long empresaId, ProductoRequest req) {
        if (productoRepository.existsByEmpresaIdAndCodigoBarras(empresaId, req.codigoBarras())) {
            throw new IllegalArgumentException("Ya existe un producto con el código " + req.codigoBarras() + ".");
        }
        Producto p = new Producto();
        p.setEmpresa(empresaRepository.getReferenceById(empresaId));
        aplicar(p, req);
        productoRepository.save(p);
        return toResponse(p);
    }

    @Transactional
    public ProductoResponse actualizar(Long empresaId, Long id, ProductoRequest req) {
        Producto p = productoRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        aplicar(p, req);
        productoRepository.save(p);
        return toResponse(p);
    }

    @Transactional
    public void eliminar(Long empresaId, Long id) {
        Producto p = productoRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        if (matriculaRepository.existsByProductoId(id)) {
            throw new IllegalArgumentException("El producto está matriculado en una posición; quítalo primero.");
        }
        productoRepository.delete(p);
    }

    @Transactional
    public ImportResultado importar(Long empresaId, MultipartFile file) {
        List<String> mensajes = new ArrayList<>();
        int importados = 0, actualizados = 0, errores = 0;

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                String codigo = str(fmt, row.getCell(0));
                String nombre = str(fmt, row.getCell(1));
                if (isBlank(codigo) && isBlank(nombre)) continue;
                try {
                    if (isBlank(codigo)) throw new IllegalArgumentException("código vacío");
                    if (isBlank(nombre)) throw new IllegalArgumentException("nombre vacío");
                    BigDecimal peso = num(fmt, row.getCell(2));
                    BigDecimal alto = num(fmt, row.getCell(3));
                    BigDecimal ancho = num(fmt, row.getCell(4));
                    BigDecimal largo = num(fmt, row.getCell(5));

                    Producto p = productoRepository.findByEmpresaIdAndCodigoBarras(empresaId, codigo).orElse(null);
                    boolean nuevo = (p == null);
                    if (nuevo) {
                        p = new Producto();
                        p.setEmpresa(empresaRepository.getReferenceById(empresaId));
                        p.setCodigoBarras(codigo);
                    }
                    p.setNombre(nombre);
                    p.setPesoGr(peso);
                    p.setAltoCm(alto);
                    p.setAnchoCm(ancho);
                    p.setLargoCm(largo);
                    p.setVolumenCm3(volumen(alto, ancho, largo));
                    productoRepository.save(p);
                    if (nuevo) importados++; else actualizados++;
                } catch (Exception e) {
                    errores++;
                    mensajes.add("Fila " + (r + 1) + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("No se pudo leer el Excel: " + e.getMessage(), e);
        }
        return new ImportResultado(importados, actualizados, errores, mensajes);
    }

    // ---------- helpers ----------
    private void aplicar(Producto p, ProductoRequest req) {
        p.setCodigoBarras(req.codigoBarras());
        p.setNombre(req.nombre());
        p.setPesoGr(req.pesoGr());
        p.setAltoCm(req.altoCm());
        p.setAnchoCm(req.anchoCm());
        p.setLargoCm(req.largoCm());
        p.setVolumenCm3(volumen(req.altoCm(), req.anchoCm(), req.largoCm()));
    }

    private static BigDecimal volumen(BigDecimal alto, BigDecimal ancho, BigDecimal largo) {
        if (alto == null || ancho == null || largo == null) return null;
        return alto.multiply(ancho).multiply(largo);
    }

    private ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigoBarras(), p.getNombre(),
                p.getPesoGr(), p.getAltoCm(), p.getAnchoCm(), p.getLargoCm(), p.getVolumenCm3(), p.isActivo());
    }

    private static String str(DataFormatter fmt, Cell c) {
        return c == null ? null : fmt.formatCellValue(c).trim();
    }

    private static BigDecimal num(DataFormatter fmt, Cell c) {
        if (c == null) return null;
        if (c.getCellType() == CellType.NUMERIC) return BigDecimal.valueOf(c.getNumericCellValue());
        String s = fmt.formatCellValue(c).trim().replace(",", ".");
        return s.isEmpty() ? null : new BigDecimal(s);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
