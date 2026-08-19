package com.picku.service;

import com.picku.domain.*;
import com.picku.repository.*;
import com.picku.web.dto.ImportResultado;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Importa pedidos/facturas desde Excel y calcula la caja de cada pedido.
 * Formato (fila 1 = cabecera): Factura | Cliente | CodProducto | Cantidad.
 * El producto debe existir (configurado previamente) por su código de barras.
 */
@Service
public class PedidoImportService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final EstadoProductoRepository estadoProductoRepository;
    private final ImportacionPedidoRepository importacionRepository;
    private final EmpresaRepository empresaRepository;
    private final CajaCalculoService cajaCalculoService;

    public PedidoImportService(PedidoRepository pedidoRepository,
                               ProductoRepository productoRepository,
                               EstadoProductoRepository estadoProductoRepository,
                               ImportacionPedidoRepository importacionRepository,
                               EmpresaRepository empresaRepository,
                               CajaCalculoService cajaCalculoService) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.estadoProductoRepository = estadoProductoRepository;
        this.importacionRepository = importacionRepository;
        this.empresaRepository = empresaRepository;
        this.cajaCalculoService = cajaCalculoService;
    }

    @Transactional
    public ImportResultado importar(Long empresaId, Usuario usuario, MultipartFile file) {
        EstadoProducto pendiente = estadoProductoRepository.findById(EstadoProducto.PENDIENTE)
                .orElseThrow(() -> new IllegalStateException("Falta el catálogo estado_producto."));

        ImportacionPedido imp = new ImportacionPedido();
        imp.setEmpresa(empresaRepository.getReferenceById(empresaId));
        imp.setUsuario(usuario);
        imp.setArchivo(file.getOriginalFilename());
        importacionRepository.save(imp);

        Map<String, Pedido> pedidos = new LinkedHashMap<>();
        List<String> errores = new ArrayList<>();
        int total = 0, ok = 0;

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                String factura = str(fmt, row.getCell(0));
                String cliente = str(fmt, row.getCell(1));
                String codProd = str(fmt, row.getCell(2));
                if (isBlank(factura) && isBlank(codProd)) continue;
                total++;
                try {
                    if (isBlank(factura)) throw new IllegalArgumentException("factura vacía");
                    if (isBlank(codProd)) throw new IllegalArgumentException("código de producto vacío");
                    BigDecimal cant = num(fmt, row.getCell(3));
                    if (cant == null || cant.signum() <= 0) throw new IllegalArgumentException("cantidad inválida");

                    Producto producto = productoRepository.findByEmpresaIdAndCodigoBarras(empresaId, codProd)
                            .orElseThrow(() -> new IllegalArgumentException("producto no configurado: " + codProd));

                    Pedido pedido = pedidos.get(factura);
                    if (pedido == null) {
                        pedido = pedidoRepository.findByEmpresaIdAndNumeroFactura(empresaId, factura).orElse(null);
                        if (pedido == null) {
                            pedido = new Pedido();
                            pedido.setEmpresa(empresaRepository.getReferenceById(empresaId));
                            pedido.setNumeroFactura(factura);
                            pedido.setCliente(cliente);
                            pedido.setImportacion(imp);
                        }
                        pedidos.put(factura, pedido);
                    }

                    final Long prodId = producto.getId();
                    PedidoDetalle det = pedido.getDetalles().stream()
                            .filter(d -> prodId.equals(d.getProducto().getId()))
                            .findFirst().orElse(null);
                    if (det == null) {
                        det = new PedidoDetalle();
                        det.setPedido(pedido);
                        det.setProducto(producto);
                        det.setCantidad(cant);
                        det.setEstadoProducto(pendiente);
                        pedido.getDetalles().add(det);
                    } else {
                        det.setCantidad(det.getCantidad().add(cant));
                    }
                    ok++;
                } catch (Exception e) {
                    errores.add("Fila " + (r + 1) + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("No se pudo leer el Excel: " + e.getMessage(), e);
        }

        for (Pedido p : pedidos.values()) {
            cajaCalculoService.calcular(empresaId, p);
            pedidoRepository.save(p);
        }

        imp.setTotalRegistros(total);
        imp.setTotalOk(ok);
        imp.setTotalError(total - ok);
        imp.setEstado(errores.isEmpty() ? "PROCESADO" : "CON_ERRORES");
        importacionRepository.save(imp);

        return new ImportResultado(pedidos.size(), 0, total - ok, errores);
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
