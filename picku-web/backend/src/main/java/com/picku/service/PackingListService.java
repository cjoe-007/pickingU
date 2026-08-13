package com.picku.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.domain.PosicionOrden;
import com.picku.repository.PedidoRepository;
import com.picku.repository.PosicionOrdenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/** Genera la lista de empaque en PDF (4x6"), independiente de la impresora. */
@Service
public class PackingListService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PedidoRepository pedidoRepository;
    private final PosicionOrdenRepository posicionRepository;

    public PackingListService(PedidoRepository pedidoRepository,
                              PosicionOrdenRepository posicionRepository) {
        this.pedidoRepository = pedidoRepository;
        this.posicionRepository = posicionRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generar(Long pedidoId) {
        Pedido p = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        PosicionOrden pos = posicionRepository.findFirstByPedidoId(pedidoId).orElse(null);
        String olaLinea = pos != null
                ? pos.getLineaSacado().getOla().getCodigo() + " / L" + pos.getLineaSacado().getNumero()
                : "-";

        Font title = FontFactory.getFont(FontFactory.HELVETICA, 15, Font.BOLD);
        Font small = FontFactory.getFont(FontFactory.HELVETICA, 8);
        Font smallB = FontFactory.getFont(FontFactory.HELVETICA, 8, Font.BOLD);
        Font cellF = FontFactory.getFont(FontFactory.HELVETICA, 7);

        try {
            Document doc = new Document(new Rectangle(288, 432), 14, 14, 14, 14); // 4x6"
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(doc, baos);
            doc.open();

            doc.add(new Paragraph("LISTA DE EMPAQUE", title));
            doc.add(new Paragraph("PickU - Packing List", small));

            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setWidths(new int[]{35, 65});
            info.setSpacingBefore(6);
            kv(info, "Orden:", p.getNumeroOrden(), smallB, small);
            kv(info, "Cliente:", p.getCliente() != null ? p.getCliente().getRazonSocial() : "-", smallB, small);
            kv(info, "Fecha:", p.getCreadoEn() != null ? p.getCreadoEn().format(FECHA) : "-", smallB, small);
            kv(info, "Ola / Linea:", olaLinea, smallB, small);
            kv(info, "Bulto(s):", String.valueOf(p.getBultos() != null ? p.getBultos() : 1), smallB, small);
            kv(info, "Peso:", p.getPesoKg() != null ? strip(p.getPesoKg()) + " kg" : "-", smallB, small);
            doc.add(info);

            Barcode128 code = new Barcode128();
            code.setCode(p.getNumeroOrden());
            code.setBarHeight(34);
            Image barImg = code.createImageWithBarcode(writer.getDirectContent(), null, null);
            barImg.setSpacingBefore(8);
            doc.add(barImg);

            PdfPTable t = new PdfPTable(3);
            t.setWidthPercentage(100);
            t.setWidths(new int[]{34, 50, 16});
            t.setSpacingBefore(10);
            t.addCell(head("SKU", smallB));
            t.addCell(head("DESCRIPCION", smallB));
            t.addCell(head("CANT", smallB));
            for (PedidoDetalle d : p.getDetalles()) {
                t.addCell(body(d.getProducto().getSku(), cellF));
                t.addCell(body(d.getProducto().getDescripcion(), cellF));
                t.addCell(body(strip(d.getCantidadSolicitada()), cellF));
            }
            doc.add(t);

            doc.add(new Paragraph("\nPickeado por: ______________    Empacado por: ______________", small));

            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar la lista de empaque: " + e.getMessage(), e);
        }
    }

    private static void kv(PdfPTable t, String k, String v, Font kf, Font vf) {
        t.addCell(noBorder(new Phrase(k, kf)));
        t.addCell(noBorder(new Phrase(v, vf)));
    }

    private static PdfPCell noBorder(Phrase p) {
        PdfPCell c = new PdfPCell(p);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(1.5f);
        return c;
    }

    private static PdfPCell head(String s, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(s, f));
        c.setBorder(Rectangle.BOTTOM);
        c.setPadding(2f);
        return c;
    }

    private static PdfPCell body(String s, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(s, f));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(2f);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        return c;
    }

    private static String strip(BigDecimal d) {
        return d == null ? "" : d.stripTrailingZeros().toPlainString();
    }
}
