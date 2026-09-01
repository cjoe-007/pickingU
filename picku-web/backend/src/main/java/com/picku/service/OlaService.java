package com.picku.service;

import com.picku.domain.EstadoDetalle;
import com.picku.domain.EstadoOla;
import com.picku.domain.EstadoPedido;
import com.picku.domain.Ola;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.Sede;
import com.picku.domain.Usuario;
import com.picku.repository.OlaRepository;
import com.picku.repository.PedidoRepository;
import com.picku.repository.SedeRepository;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.OlaDetailResponse;
import com.picku.web.dto.OlaResponse;
import com.picku.web.dto.PedidoResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Olas por sede: creación, cierre e importación de facturas. */
@Service
public class OlaService {

    private static final DateTimeFormatter COD = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm");

    private final OlaRepository olaRepository;
    private final PedidoRepository pedidoRepository;
    private final SedeRepository sedeRepository;
    private final FacturaImportService facturaImportService;
    private final FacturaBarcodesPdfService facturaBarcodesPdfService;
    private final AuditoriaService auditoriaService;
    private final PasswordEncoder passwordEncoder;

    public OlaService(OlaRepository olaRepository,
                      PedidoRepository pedidoRepository,
                      SedeRepository sedeRepository,
                      FacturaImportService facturaImportService,
                      FacturaBarcodesPdfService facturaBarcodesPdfService,
                      AuditoriaService auditoriaService,
                      PasswordEncoder passwordEncoder) {
        this.olaRepository = olaRepository;
        this.pedidoRepository = pedidoRepository;
        this.sedeRepository = sedeRepository;
        this.facturaImportService = facturaImportService;
        this.facturaBarcodesPdfService = facturaBarcodesPdfService;
        this.auditoriaService = auditoriaService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<OlaResponse> listar(Long sedeId) {
        return olaRepository.findBySedeIdOrderByCreadoEnDesc(sedeId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public OlaResponse crear(Long sedeId, String codigo) {
        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalStateException("Sede no encontrada."));
        String cod = (codigo == null || codigo.isBlank()) ? generarCodigo(sedeId) : codigo.trim();
        if (olaRepository.existsBySedeIdAndCodigo(sedeId, cod)) {
            throw new IllegalArgumentException("Ya existe una ola con el código '" + cod + "'.");
        }
        Ola ola = new Ola();
        ola.setSede(sede);
        ola.setCodigo(cod);
        ola.setEstado(EstadoOla.ABIERTA);
        olaRepository.save(ola);
        return toResponse(ola);
    }

    @Transactional(readOnly = true)
    public OlaDetailResponse detalle(Long sedeId, Long olaId) {
        Ola ola = obtener(sedeId, olaId);
        List<PedidoResponse> pedidos = pedidoRepository.findByOlaIdOrderByNumeroFactura(olaId).stream()
                .map(this::toPedido).toList();
        return new OlaDetailResponse(ola.getId(), ola.getCodigo(), ola.getEstado().name(), pedidos);
    }

    @Transactional
    public OlaResponse cerrar(Long sedeId, Long olaId) {
        Ola ola = obtener(sedeId, olaId);
        if (ola.getEstado() == EstadoOla.CERRADA) {
            throw new IllegalArgumentException("La ola ya está cerrada.");
        }
        ola.setEstado(EstadoOla.CERRADA);
        ola.setCerradoEn(OffsetDateTime.now(ZoneOffset.UTC));
        olaRepository.save(ola);
        return toResponse(ola);
    }

    @Transactional
    public ImportResultado importar(Long sedeId, com.picku.domain.Usuario actor, Long olaId, MultipartFile file) {
        Ola ola = obtener(sedeId, olaId);
        if (ola.getEstado() != EstadoOla.ABIERTA) {
            throw new IllegalArgumentException("Solo se pueden anexar facturas a una ola ABIERTA.");
        }
        ImportResultado resultado = facturaImportService.importar(ola, file);
        auditoriaService.importacion(actor, ola.getSede(), resultado.importados(), resultado.errores());
        return resultado;
    }

    /** Reapertura por ADMIN: re-confirma su contraseña y reinicia los pedidos elegidos a PENDIENTE. */
    @Transactional
    public OlaResponse reabrir(Long sedeId, Usuario admin, Long olaId, String password, List<Long> pedidoIds) {
        Ola ola = obtener(sedeId, olaId);
        if (ola.getEstado() != EstadoOla.CERRADA) {
            throw new IllegalArgumentException("La ola no está cerrada.");
        }
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new IllegalArgumentException("Contraseña incorrecta.");
        }
        ola.setEstado(EstadoOla.ABIERTA);
        ola.setCerradoEn(null);
        olaRepository.save(ola);

        int reiniciados = 0;
        for (Long pedidoId : pedidoIds) {
            Pedido pedido = pedidoRepository.findByIdAndSedeId(pedidoId, sedeId).orElse(null);
            if (pedido == null || !pedido.getOla().getId().equals(olaId)) {
                continue;
            }
            pedido.setPickeador(null);
            pedido.setEstado(EstadoPedido.PENDIENTE);
            for (PedidoDetalle d : pedido.getDetalles()) {
                d.setCantidadPickeada(0);
                d.setEstado(EstadoDetalle.PENDIENTE);
            }
            pedidoRepository.save(pedido);
            reiniciados++;
        }
        auditoriaService.olaReabierta(admin, ola, reiniciados);
        return toResponse(ola);
    }

    @Transactional(readOnly = true)
    public byte[] pdfFacturas(Long sedeId, Long olaId, Integer cantidad) {
        Ola ola = obtener(sedeId, olaId);
        List<Pedido> pedidos = pedidoRepository.findByOlaIdOrderByNumeroFactura(olaId);
        if (pedidos.isEmpty()) {
            throw new IllegalArgumentException("La ola no tiene facturas.");
        }
        if (cantidad != null && cantidad > 0 && cantidad < pedidos.size()) {
            pedidos = pedidos.subList(0, cantidad);
        }
        String titulo = ola.getSede().getNombre() + " · Ola " + ola.getCodigo();
        return facturaBarcodesPdfService.generar(titulo, pedidos);
    }

    private Ola obtener(Long sedeId, Long olaId) {
        return olaRepository.findByIdAndSedeId(olaId, sedeId)
                .orElseThrow(() -> new IllegalArgumentException("Ola no encontrada en esta sede."));
    }

    private String generarCodigo(Long sedeId) {
        String base = "OLA-" + OffsetDateTime.now(ZoneOffset.UTC).format(COD);
        String cod = base;
        int n = 1;
        while (olaRepository.existsBySedeIdAndCodigo(sedeId, cod)) {
            cod = base + "-" + (++n);
        }
        return cod;
    }

    private OlaResponse toResponse(Ola ola) {
        return new OlaResponse(
                ola.getId(), ola.getCodigo(), ola.getEstado().name(),
                ola.getCreadoEn() == null ? null : ola.getCreadoEn().toString(),
                ola.getCerradoEn() == null ? null : ola.getCerradoEn().toString(),
                pedidoRepository.countByOlaId(ola.getId()));
    }

    private PedidoResponse toPedido(Pedido p) {
        return new PedidoResponse(
                p.getId(), p.getNumeroFactura(), p.getCliente(), p.getEstado().name(),
                p.getDetalles().size(), p.getVolumenTotalCm3(),
                p.getCaja() == null ? null : p.getCaja().getId(),
                p.getCaja() == null ? null : p.getCaja().getNombre());
    }
}
