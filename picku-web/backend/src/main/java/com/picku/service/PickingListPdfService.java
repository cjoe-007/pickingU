package com.picku.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Genera la picking list de un pedido en PDF con el código de barras (Code128) de la factura. */
@Service
public class PickingListPdfService {

    public byte[] generar(Pedido pedido, Map<Long, Integer> posiciones) {
        Font h1 = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font label = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, baos);
            doc.open();

            doc.add(new Paragraph("Lista de picking", h1));

            Barcode128 code = new Barcode128();
            code.setCode(pedido.getNumeroFactura());
            Image barcode = code.createImageWithBarcode(writer.getDirectContent(), null, null);
            barcode.setAlignment(Image.ALIGN_LEFT);
            doc.add(barcode);

            doc.add(linea("Factura: ", pedido.getNumeroFactura(), label, normal));
            doc.add(linea("Cliente: ", pedido.getCliente() == null ? "—" : pedido.getCliente(), label, normal));
            doc.add(linea("Ola: ", pedido.getOla().getCodigo(), label, normal));
            doc.add(linea("Sede: ", pedido.getSede().getNombre(), label, normal));
            doc.add(linea("Caja: ", pedido.getCaja() == null ? "sin caja" : pedido.getCaja().getNombre(), label, normal));
            doc.add(new Paragraph(" ", normal));

            PdfPTable table = new PdfPTable(new float[]{1.5f, 3f, 5f, 1.5f});
            table.setWidthPercentage(100);
            encabezado(table, label, "Posición", "Código", "Producto", "Cant.");

            List<PedidoDetalle> detalles = pedido.getDetalles().stream()
                    .sorted(Comparator.comparing((PedidoDetalle d) -> {
                        Integer pos = posiciones.get(d.getProducto().getId());
                        return pos == null ? Integer.MAX_VALUE : pos;
                    }).thenComparing(d -> d.getProducto().getNombre()))
                    .toList();

            for (PedidoDetalle d : detalles) {
                Integer pos = posiciones.get(d.getProducto().getId());
                celda(table, normal, pos == null ? "—" : ("Pos " + pos));
                celda(table, normal, d.getProducto().getCodigoBarras());
                celda(table, normal, d.getProducto().getNombre());
                celda(table, normal, String.valueOf(d.getCantidad()));
            }
            doc.add(table);
            doc.close();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el PDF: " + ex.getMessage());
        }
        return baos.toByteArray();
    }

    private Paragraph linea(String etiqueta, String valor, Font label, Font normal) {
        Paragraph p = new Paragraph();
        p.add(new com.lowagie.text.Chunk(etiqueta, label));
        p.add(new com.lowagie.text.Chunk(valor, normal));
        return p;
    }

    private void encabezado(PdfPTable table, Font font, String... titulos) {
        for (String t : titulos) {
            PdfPCell cell = new PdfPCell(new Paragraph(t, font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    private void celda(PdfPTable table, Font font, String texto) {
        PdfPCell cell = new PdfPCell(new Paragraph(texto, font));
        cell.setPadding(5);
        table.addCell(cell);
    }
}
