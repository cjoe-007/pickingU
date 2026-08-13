package com.picku.service;

import com.picku.domain.PedidoDetalle;
import com.picku.repository.MovimientoPickingRepository;
import com.picku.repository.PedidoDetalleRepository;
import com.picku.web.dto.FaltanteResponse;
import com.picku.web.dto.ProductividadResponse;
import com.picku.web.dto.ReporteEstadoResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ReporteService {

    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final MovimientoPickingRepository movimientoRepository;

    public ReporteService(PedidoDetalleRepository pedidoDetalleRepository,
                          MovimientoPickingRepository movimientoRepository) {
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public List<ReporteEstadoResponse> estados(Long olaId) {
        return pedidoDetalleRepository.contarPorEstado(olaId).stream()
                .map(r -> new ReporteEstadoResponse((String) r[0], ((Number) r[1]).longValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FaltanteResponse> faltantes(Long olaId) {
        return pedidoDetalleRepository.faltantes(olaId).stream()
                .map(d -> new FaltanteResponse(
                        d.getPedido().getNumeroOrden(),
                        d.getProducto().getSku(),
                        d.getProducto().getDescripcion(),
                        d.getCantidadSolicitada(),
                        d.getCantidadPickeada()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductividadResponse> productividad() {
        return movimientoRepository.productividadPorPesador().stream()
                .map(r -> new ProductividadResponse(
                        (String) r[0],
                        ((Number) r[1]).longValue(),
                        ((Number) r[2]).doubleValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] excel(Long olaId) {
        List<PedidoDetalle> detalles = olaId != null
                ? pedidoDetalleRepository.findByPedidoOlaId(olaId)
                : pedidoDetalleRepository.findAll();

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Picking");

            CellStyle headStyle = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            headStyle.setFont(bold);

            String[] cols = {"Orden", "SKU", "Producto", "Solicitada", "Pickeada", "Estado"};
            Row h = sheet.createRow(0);
            for (int i = 0; i < cols.length; i++) {
                Cell c = h.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headStyle);
            }

            int r = 1;
            for (PedidoDetalle d : detalles) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(d.getPedido().getNumeroOrden());
                row.createCell(1).setCellValue(d.getProducto().getSku());
                row.createCell(2).setCellValue(d.getProducto().getDescripcion());
                row.createCell(3).setCellValue(toDouble(d.getCantidadSolicitada()));
                row.createCell(4).setCellValue(toDouble(d.getCantidadPickeada()));
                row.createCell(5).setCellValue(d.getEstadoProducto().getCodigo());
            }
            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }

            wb.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el Excel: " + e.getMessage(), e);
        }
    }

    private static double toDouble(BigDecimal d) {
        return d == null ? 0d : d.doubleValue();
    }
}
