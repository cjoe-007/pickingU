package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.ImportacionResultado;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Importa pedidos desde Excel (.xlsx).
 * Formato esperado (fila 0 = cabecera; datos desde la fila 1):
 *   A: Orden | B: CodProducto | C: Nombre | D: Cantidad
 * Es la implementación EXCEL de la fuente de pedidos; a futuro se agrega
 * una fuente SERVICIO reutilizando el resto del flujo.
 */
@Service
public class ImportacionPedidoService {

    private final ImportacionPedidoRepository importacionRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final EstadoProductoRepository estadoProductoRepository;

    public ImportacionPedidoService(ImportacionPedidoRepository importacionRepository,
                                    PedidoRepository pedidoRepository,
                                    ProductoRepository productoRepository,
                                    EstadoProductoRepository estadoProductoRepository) {
        this.importacionRepository = importacionRepository;
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.estadoProductoRepository = estadoProductoRepository;
    }

    @Transactional
    public ImportacionResultado importar(MultipartFile file, Usuario usuario) {
        EstadoProducto pendiente = estadoProductoRepository.findById(EstadoProducto.PENDIENTE)
                .orElseThrow(() -> new IllegalStateException("Falta el catálogo estado_producto (Flyway V1)."));

        ImportacionPedido imp = new ImportacionPedido();
        imp.setArchivo(file.getOriginalFilename());
        imp.setUsuario(usuario);
        importacionRepository.save(imp);   // persistido para poder referenciarlo desde pedido

        List<String> errores = new ArrayList<>();
        int total = 0;
        int ok = 0;

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();
            int lastRow = sheet.getLastRowNum();

            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String orden = str(fmt, row.getCell(0));
                String codProd = str(fmt, row.getCell(1));
                String nombre = str(fmt, row.getCell(2));

                if (isBlank(orden) && isBlank(codProd)) {
                    continue; // fila vacía, no cuenta
                }
                total++;
                try {
                    if (isBlank(orden)) {
                        throw new IllegalArgumentException("orden vacía");
                    }
                    if (isBlank(codProd)) {
                        throw new IllegalArgumentException("código de producto vacío");
                    }
                    BigDecimal cantidad = num(fmt, row.getCell(3));
                    if (cantidad == null || cantidad.signum() <= 0) {
                        throw new IllegalArgumentException("cantidad inválida");
                    }

                    Producto producto = productoRepository.findBySku(codProd).orElseGet(() -> {
                        Producto p = new Producto();
                        p.setSku(codProd);
                        p.setCodigoBarras(codProd);
                        p.setDescripcion(isBlank(nombre) ? codProd : nombre);
                        return productoRepository.save(p);
                    });

                    Pedido pedido = pedidoRepository.findByNumeroOrden(orden).orElseGet(() -> {
                        Pedido nuevo = new Pedido();
                        nuevo.setNumeroOrden(orden);
                        nuevo.setImportacion(imp);
                        return nuevo;
                    });

                    PedidoDetalle det = pedido.getDetalles().stream()
                            .filter(d -> d.getProducto().getId().equals(producto.getId()))
                            .findFirst()
                            .orElse(null);
                    if (det == null) {
                        det = new PedidoDetalle();
                        det.setPedido(pedido);
                        det.setProducto(producto);
                        det.setCantidadSolicitada(cantidad);
                        det.setEstadoProducto(pendiente);
                        pedido.getDetalles().add(det);
                    } else {
                        det.setCantidadSolicitada(det.getCantidadSolicitada().add(cantidad));
                    }
                    pedidoRepository.save(pedido);
                    ok++;
                } catch (Exception e) {
                    errores.add("Fila " + (r + 1) + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("No se pudo leer el Excel: " + e.getMessage(), e);
        }

        imp.setTotalRegistros(total);
        imp.setTotalOk(ok);
        imp.setTotalError(total - ok);
        imp.setEstado(errores.isEmpty() ? "PROCESADO" : "CON_ERRORES");
        importacionRepository.save(imp);

        return new ImportacionResultado(imp.getId(), total, ok, total - ok, imp.getEstado(), errores);
    }

    private static String str(DataFormatter fmt, Cell cell) {
        return cell == null ? null : fmt.formatCellValue(cell).trim();
    }

    private static BigDecimal num(DataFormatter fmt, Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String s = fmt.formatCellValue(cell).trim().replace(",", ".");
        if (s.isEmpty()) {
            return null;
        }
        return new BigDecimal(s);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
