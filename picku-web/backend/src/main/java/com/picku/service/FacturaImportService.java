package com.picku.service;

import com.picku.domain.EstadoDetalle;
import com.picku.domain.EstadoPedido;
import com.picku.domain.Ola;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.Producto;
import com.picku.domain.Sede;
import com.picku.repository.PedidoRepository;
import com.picku.repository.ProductoRepository;
import com.picku.web.dto.ImportResultado;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Importa un Excel de facturas y las anexa a una ola (por sede).
 * Columnas: numero_factura, cliente, codigo_barras, cantidad (encabezados flexibles).
 * Cada factura = un pedido; se agrupan sus líneas y se calcula la caja por volumen.
 */
@Service
public class FacturaImportService {

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final CajaCalculoService cajaCalculoService;
    private final DataFormatter fmt = new DataFormatter();

    public FacturaImportService(ProductoRepository productoRepository,
                                PedidoRepository pedidoRepository,
                                CajaCalculoService cajaCalculoService) {
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
        this.cajaCalculoService = cajaCalculoService;
    }

    /** Agrupación temporal de una factura mientras se lee el Excel. */
    private static class Agg {
        String cliente = "";
        final LinkedHashMap<Long, Integer> cantidades = new LinkedHashMap<>();
        final Map<Long, Producto> productos = new HashMap<>();
        boolean error = false;
    }

    @Transactional
    public ImportResultado importar(Ola ola, MultipartFile file) {
        Sede sede = ola.getSede();
        Long empresaId = sede.getEmpresa().getId();
        int importados = 0, errores = 0;
        List<String> mensajes = new ArrayList<>();
        LinkedHashMap<String, Agg> facturas = new LinkedHashMap<>();

        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            if (header == null) {
                throw new IllegalArgumentException("El archivo no tiene encabezados.");
            }
            Map<String, Integer> col = mapearColumnas(header);
            requerir(col, "factura");
            requerir(col, "codigo");
            requerir(col, "cantidad");

            for (int r = header.getRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || esFilaVacia(row)) { continue; }
                String factura = texto(row, col.get("factura"));
                if (factura.isBlank()) { continue; }
                Agg agg = facturas.computeIfAbsent(factura, k -> new Agg());

                String cliente = texto(row, col.get("cliente"));
                if (!cliente.isBlank() && agg.cliente.isBlank()) { agg.cliente = cliente; }

                String codigo = texto(row, col.get("codigo"));
                Integer cantidad = entero(row, col.get("cantidad"));
                if (codigo.isBlank() || cantidad == null || cantidad < 1) {
                    agg.error = true;
                    mensajes.add("Factura " + factura + ": línea inválida (código/cantidad).");
                    continue;
                }
                Producto producto = productoRepository.findByEmpresaIdAndCodigoBarras(empresaId, codigo).orElse(null);
                if (producto == null) {
                    agg.error = true;
                    mensajes.add("Factura " + factura + ": producto '" + codigo + "' no existe.");
                    continue;
                }
                agg.productos.putIfAbsent(producto.getId(), producto);
                agg.cantidades.merge(producto.getId(), cantidad, Integer::sum);
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("No se pudo leer el archivo: " + ex.getMessage());
        }

        for (Map.Entry<String, Agg> e : facturas.entrySet()) {
            String numeroFactura = e.getKey();
            Agg agg = e.getValue();
            if (agg.error) {
                errores++;
                continue;   // factura con líneas inválidas: no se crea
            }
            if (agg.cantidades.isEmpty()) {
                errores++;
                mensajes.add("Factura " + numeroFactura + ": sin líneas.");
                continue;
            }
            if (pedidoRepository.existsBySedeIdAndNumeroFactura(sede.getId(), numeroFactura)) {
                errores++;
                mensajes.add("Factura " + numeroFactura + ": ya existe en la sede.");
                continue;
            }

            Pedido pedido = new Pedido();
            pedido.setSede(sede);
            pedido.setOla(ola);
            pedido.setNumeroFactura(numeroFactura);
            pedido.setCliente(agg.cliente.isBlank() ? null : agg.cliente);
            pedido.setEstado(EstadoPedido.PENDIENTE);

            BigDecimal total = null;
            for (Map.Entry<Long, Integer> item : agg.cantidades.entrySet()) {
                Producto producto = agg.productos.get(item.getKey());
                int cantidad = item.getValue();
                PedidoDetalle d = new PedidoDetalle();
                d.setPedido(pedido);
                d.setProducto(producto);
                d.setCantidad(cantidad);
                d.setCantidadPickeada(0);
                d.setEstado(EstadoDetalle.PENDIENTE);
                pedido.getDetalles().add(d);

                if (producto.getVolumenCm3() != null) {
                    BigDecimal sub = producto.getVolumenCm3().multiply(BigDecimal.valueOf(cantidad));
                    total = (total == null) ? sub : total.add(sub);
                }
            }
            pedido.setVolumenTotalCm3(total);
            pedido.setCaja(cajaCalculoService.elegir(empresaId, total));
            pedidoRepository.save(pedido);
            importados++;
        }
        return new ImportResultado(importados, 0, errores, mensajes);
    }

    // ---------------------------------------------------------------- Helpers

    private Map<String, Integer> mapearColumnas(Row header) {
        Map<String, Integer> col = new HashMap<>();
        for (int c = header.getFirstCellNum(); c < header.getLastCellNum(); c++) {
            Cell cell = header.getCell(c);
            if (cell == null) { continue; }
            String h = norm(fmt.formatCellValue(cell));
            switch (h) {
                case "numerofactura", "factura", "nrofactura", "nfactura", "pedido", "documento", "doc" ->
                        col.putIfAbsent("factura", c);
                case "cliente", "nombrecliente", "razonsocial" -> col.putIfAbsent("cliente", c);
                case "codigobarras", "codigo", "codigodebarras", "barcode", "producto", "sku" ->
                        col.putIfAbsent("codigo", c);
                case "cantidad", "cant", "qty", "unidades", "cantidadsolicitada" ->
                        col.putIfAbsent("cantidad", c);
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

    private Integer entero(Row row, Integer c) {
        if (c == null) { return null; }
        Cell cell = row.getCell(c);
        if (cell == null) { return null; }
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) Math.round(cell.getNumericCellValue());
        }
        String s = fmt.formatCellValue(cell).trim();
        if (s.isBlank()) { return null; }
        try { return (int) Math.round(Double.parseDouble(s.replace(",", "."))); }
        catch (NumberFormatException e) { return null; }
    }

    private String norm(String s) {
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return n.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}
