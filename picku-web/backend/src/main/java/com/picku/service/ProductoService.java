package com.picku.service;

import com.picku.domain.Empresa;
import com.picku.domain.Producto;
import com.picku.domain.TipoProducto;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.MatriculaRepository;
import com.picku.repository.ProductoRepository;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.ProductoRequest;
import com.picku.web.dto.ProductoResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Productos (y cajas EMPAQUE) por empresa: CRUD + importación desde Excel. */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final EmpresaRepository empresaRepository;
    private final MatriculaRepository matriculaRepository;
    private final DataFormatter fmt = new DataFormatter();

    public ProductoService(ProductoRepository productoRepository,
                           EmpresaRepository empresaRepository,
                           MatriculaRepository matriculaRepository) {
        this.productoRepository = productoRepository;
        this.empresaRepository = empresaRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long empresaId, String tipo) {
        List<Producto> productos = (tipo == null || tipo.isBlank())
                ? productoRepository.findByEmpresaIdOrderByNombre(empresaId)
                : productoRepository.findByEmpresaIdAndTipoOrderByNombre(empresaId, parseTipo(tipo));
        return productos.stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProductoResponse crear(Long empresaId, ProductoRequest req) {
        String codigo = req.codigoBarras().trim();
        if (productoRepository.existsByEmpresaIdAndCodigoBarras(empresaId, codigo)) {
            throw new IllegalArgumentException("Ya existe un producto con el código '" + codigo + "'.");
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new IllegalStateException("Empresa no encontrada."));
        Producto p = new Producto();
        p.setEmpresa(empresa);
        p.setCodigoBarras(codigo);
        aplicar(p, req);
        productoRepository.save(p);
        return toResponse(p);
    }

    @Transactional
    public ProductoResponse actualizar(Long empresaId, Long id, ProductoRequest req) {
        Producto p = productoRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        String codigo = req.codigoBarras().trim();
        if (!p.getCodigoBarras().equals(codigo)
                && productoRepository.existsByEmpresaIdAndCodigoBarras(empresaId, codigo)) {
            throw new IllegalArgumentException("Ya existe un producto con el código '" + codigo + "'.");
        }
        p.setCodigoBarras(codigo);
        aplicar(p, req);
        productoRepository.save(p);
        return toResponse(p);
    }

    @Transactional
    public void eliminar(Long empresaId, Long id) {
        Producto p = productoRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        if (matriculaRepository.existsByProductoId(id)) {
            throw new IllegalArgumentException("El producto está matriculado; quita la matrícula primero.");
        }
        productoRepository.delete(p);
    }

    // ---------------------------------------------------------------- Import

    @Transactional
    public ImportResultado importar(Long empresaId, MultipartFile file) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new IllegalStateException("Empresa no encontrada."));
        int importados = 0, actualizados = 0, errores = 0;
        List<String> mensajes = new ArrayList<>();

        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            if (header == null) {
                throw new IllegalArgumentException("El archivo no tiene encabezados.");
            }
            Map<String, Integer> col = mapearColumnas(header);
            requerir(col, "codigo");
            requerir(col, "nombre");

            for (int r = header.getRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || esFilaVacia(row)) { continue; }
                try {
                    String codigo = texto(row, col.get("codigo"));
                    String nombre = texto(row, col.get("nombre"));
                    if (codigo.isBlank() || nombre.isBlank()) {
                        errores++; mensajes.add("Fila " + (r + 1) + ": código o nombre vacío."); continue;
                    }
                    TipoProducto tipo = col.containsKey("tipo")
                            ? parseTipo(texto(row, col.get("tipo"))) : TipoProducto.PRODUCTO;

                    Producto p = productoRepository.findByEmpresaIdAndCodigoBarras(empresaId, codigo)
                            .orElse(null);
                    boolean nuevo = (p == null);
                    if (nuevo) { p = new Producto(); p.setEmpresa(empresa); p.setCodigoBarras(codigo); }

                    p.setNombre(nombre);
                    p.setTipo(tipo);
                    p.setPesoGr(entero(row, col.get("peso")));
                    p.setAltoCm(numero(row, col.get("alto")));
                    p.setAnchoCm(numero(row, col.get("ancho")));
                    p.setLargoCm(numero(row, col.get("largo")));
                    if (col.containsKey("pickeable")) {
                        p.setPickeable(parseBool(texto(row, col.get("pickeable"))));
                    } else if (nuevo) {
                        p.setPickeable(true);
                    }
                    p.recalcularVolumen();
                    productoRepository.save(p);
                    if (nuevo) { importados++; } else { actualizados++; }
                } catch (RuntimeException ex) {
                    errores++; mensajes.add("Fila " + (r + 1) + ": " + ex.getMessage());
                }
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("No se pudo leer el archivo: " + ex.getMessage());
        }
        return new ImportResultado(importados, actualizados, errores, mensajes);
    }

    private Map<String, Integer> mapearColumnas(Row header) {
        Map<String, Integer> col = new HashMap<>();
        for (int c = header.getFirstCellNum(); c < header.getLastCellNum(); c++) {
            Cell cell = header.getCell(c);
            if (cell == null) { continue; }
            String h = norm(fmt.formatCellValue(cell));
            switch (h) {
                case "codigobarras", "codigo", "codigodebarras", "barcode" -> col.putIfAbsent("codigo", c);
                case "nombre", "descripcion", "producto" -> col.putIfAbsent("nombre", c);
                case "tipo" -> col.putIfAbsent("tipo", c);
                case "pesogr", "peso", "pesog" -> col.putIfAbsent("peso", c);
                case "altocm", "alto" -> col.putIfAbsent("alto", c);
                case "anchocm", "ancho" -> col.putIfAbsent("ancho", c);
                case "largocm", "largo", "profundidad" -> col.putIfAbsent("largo", c);
                case "pickeable", "pickea", "estadopickeo", "sepuedepickear" -> col.putIfAbsent("pickeable", c);
                default -> { /* columna ignorada */ }
            }
        }
        return col;
    }

    private void requerir(Map<String, Integer> col, String clave) {
        if (!col.containsKey(clave)) {
            throw new IllegalArgumentException("Falta la columna obligatoria: " + clave);
        }
    }

    private boolean esFilaVacia(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK
                    && !fmt.formatCellValue(cell).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String texto(Row row, Integer c) {
        if (c == null) { return ""; }
        Cell cell = row.getCell(c);
        return cell == null ? "" : fmt.formatCellValue(cell).trim();
    }

    private BigDecimal numero(Row row, Integer c) {
        if (c == null) { return null; }
        Cell cell = row.getCell(c);
        if (cell == null) { return null; }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String s = fmt.formatCellValue(cell).trim().replace(",", ".");
        if (s.isBlank()) { return null; }
        try { return new BigDecimal(s); } catch (NumberFormatException e) { return null; }
    }

    private Integer entero(Row row, Integer c) {
        BigDecimal n = numero(row, c);
        return n == null ? null : n.setScale(0, java.math.RoundingMode.HALF_UP).intValue();
    }

    // ---------------------------------------------------------------- Helpers

    private void aplicar(Producto p, ProductoRequest req) {
        p.setNombre(req.nombre().trim());
        p.setTipo(parseTipo(req.tipo()));
        p.setPesoGr(req.pesoGr());
        p.setAltoCm(req.altoCm());
        p.setAnchoCm(req.anchoCm());
        p.setLargoCm(req.largoCm());
        p.setPickeable(req.pickeable() == null || req.pickeable());
        p.recalcularVolumen();
    }

    private TipoProducto parseTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) { return TipoProducto.PRODUCTO; }
        String t = norm(tipo);
        if (t.startsWith("empaque") || t.equals("caja") || t.startsWith("emp")) { return TipoProducto.EMPAQUE; }
        if (t.startsWith("producto") || t.startsWith("prod") || t.startsWith("art")) { return TipoProducto.PRODUCTO; }
        throw new IllegalArgumentException("Tipo inválido: " + tipo + " (usa PRODUCTO o EMPAQUE).");
    }

    private boolean parseBool(String s) {
        String t = norm(s);
        if (t.isBlank()) { return true; }
        return t.equals("si") || t.equals("true") || t.equals("1") || t.equals("x")
                || t.equals("verdadero") || t.equals("yes");
    }

    private String norm(String s) {
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return n.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCodigoBarras(), p.getNombre(), p.getTipo().name(),
                p.getPesoGr(), p.getAltoCm(), p.getAnchoCm(), p.getLargoCm(),
                p.getVolumenCm3(), p.isActivo(), p.isPickeable());
    }
}
