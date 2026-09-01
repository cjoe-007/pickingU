package com.picku.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfWriter;
import com.picku.domain.Linea;
import com.picku.domain.TipoLinea;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

/** PDF con el código de barras (Code128) de cada línea, para imprimir y pegar en el pasillo. */
@Service
public class LineaCodigosPdfService {

    public byte[] generar(String titulo, List<Linea> lineas) {
        Font h1 = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font label = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, baos);
            doc.open();

            Paragraph titulo1 = new Paragraph("Códigos de línea — " + titulo, h1);
            titulo1.setSpacingAfter(14f);
            doc.add(titulo1);

            for (Linea l : lineas) {
                String tipo = l.getTipo() == TipoLinea.BASE ? "BASE" : "Espejo";
                Paragraph nombre = new Paragraph("Línea " + l.getNumero() + " (" + tipo + ")", label);
                nombre.setSpacingBefore(10f);
                nombre.setSpacingAfter(4f);
                doc.add(nombre);

                Barcode128 code = new Barcode128();
                code.setCode(l.getCodigoBarras());
                Image img = code.createImageWithBarcode(writer.getDirectContent(), null, null);
                img.setAlignment(Image.ALIGN_LEFT);
                img.scalePercent(140f);
                doc.add(img);
            }
            doc.close();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el PDF de códigos: " + ex.getMessage());
        }
        return baos.toByteArray();
    }
}
