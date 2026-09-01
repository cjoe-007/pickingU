package com.picku.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfWriter;
import com.picku.domain.Pedido;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

/** PDF con el código de barras (Code128) del número de factura, para entregar a los pickeadores. */
@Service
public class FacturaBarcodesPdfService {

    public byte[] generar(String titulo, List<Pedido> pedidos) {
        Font h1 = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font label = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
        Font small = FontFactory.getFont(FontFactory.HELVETICA, 10);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, baos);
            doc.open();

            Paragraph t = new Paragraph("Códigos de factura — " + titulo, h1);
            t.setSpacingAfter(14f);
            doc.add(t);

            for (Pedido p : pedidos) {
                Paragraph nombre = new Paragraph("Factura " + p.getNumeroFactura(), label);
                nombre.setSpacingBefore(12f);
                nombre.setSpacingAfter(4f);
                doc.add(nombre);
                if (p.getCliente() != null) {
                    doc.add(new Paragraph(p.getCliente(), small));
                }

                Barcode128 code = new Barcode128();
                code.setCode(p.getNumeroFactura());
                Image img = code.createImageWithBarcode(writer.getDirectContent(), null, null);
                img.setAlignment(Image.ALIGN_LEFT);
                img.scalePercent(140f);
                doc.add(img);
            }
            doc.close();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el PDF de facturas: " + ex.getMessage());
        }
        return baos.toByteArray();
    }
}
