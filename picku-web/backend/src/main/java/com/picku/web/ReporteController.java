package com.picku.web;

import com.picku.service.ReporteService;
import com.picku.web.dto.FaltanteResponse;
import com.picku.web.dto.ProductividadResponse;
import com.picku.web.dto.ReporteEstadoResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class ReporteController {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/estados")
    public List<ReporteEstadoResponse> estados(@RequestParam(required = false) Long olaId) {
        return reporteService.estados(olaId);
    }

    @GetMapping("/faltantes")
    public List<FaltanteResponse> faltantes(@RequestParam(required = false) Long olaId) {
        return reporteService.faltantes(olaId);
    }

    @GetMapping("/productividad")
    public List<ProductividadResponse> productividad() {
        return reporteService.productividad();
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel(@RequestParam(required = false) Long olaId) {
        byte[] xls = reporteService.excel(olaId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(XLSX))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-picking.xlsx")
                .body(xls);
    }
}
