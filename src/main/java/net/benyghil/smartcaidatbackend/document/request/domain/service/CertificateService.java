package net.benyghil.smartcaidatbackend.document.request.domain.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

@Service
public class CertificateService {

    public byte[] generateLifeCertificate(Citizen citizen, RequestDocument request, String qrVerifyUrl) {
        try (var baos = new ByteArrayOutputStream()) {
            var doc = new Document(PageSize.A4, 50, 50, 60, 60);
            var writer = PdfWriter.getInstance(doc, baos);
            doc.open();

            // ======= Logo =======
            try {
                Image logo = Image.getInstance(getClass().getResource("/static/logo_ma.png"));
                logo.scaleToFit(80, 80);
                logo.setAlignment(Image.ALIGN_CENTER);
                doc.add(logo);
            } catch (Exception ex) {
                System.out.println("⚠️ Impossible de charger le logo : " + ex.getMessage());
            }

            doc.add(new Paragraph("\n"));
            // ======= En-tête officiel =======
            Paragraph header = new Paragraph(
                    "Royaume du Maroc\n" +
                            "Ministère de l'Intérieur\n" +
                            "Commandement et cercle l'msied",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.BOLD)
            );
            header.setAlignment(Element.ALIGN_CENTER);
            doc.add(header);

            doc.add(new Paragraph("\n"));

            // ======= Titre =======
            Paragraph title = new Paragraph("CERTIFICAT DE VIE",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            doc.add(new Paragraph("\n"));

            // ======= Contenu =======
            //String bodyTextAr = "يشهد قائد قيادة لمسيد أن المواطن (ة) المذكور (ة) أسفله هو (هي) على قيد الحياة إلى غاية تاريخ اليوم:\n\n";
            String bodyTextFr = "Le soussigné, le Caïd de la Caïdat Msied, certifie que la personne ci-après est en vie à la date de délivrance :\n\n";

            Paragraph body = new Paragraph(
                     bodyTextFr
                            + "Nom/Prénom : " + citizen.getLastName().value() + " " + citizen.getFirstname().value() + "\n"
                            + "CIN : " + (citizen.getCin().value() != null ? citizen.getCin().value() : "-") + "\n"
                            + "Date de naissance : " + (citizen.getDateBirth().value() != null ? citizen.getDateBirth().value() : "-") + "\n"
                            + "Adresse : " + (citizen.getAddress().value() != null ? citizen.getAddress().value() : "-") + "\n\n"
                           // + "حرر بلمسيد في : " + LocalDate.now() + "\n"
                            + "Fait à Msied, le : " + LocalDate.now() + "\n\n",
                    FontFactory.getFont(FontFactory.HELVETICA, 11)
            );
            doc.add(body);

            // ======= QR Code =======
            if (qrVerifyUrl != null) {
                var matrix = new com.google.zxing.qrcode.QRCodeWriter()
                        .encode(qrVerifyUrl, com.google.zxing.BarcodeFormat.QR_CODE, 160, 160);
                var img = toImage(matrix);
                var qr = Image.getInstance(img, null);
                qr.setAlignment(Image.ALIGN_RIGHT);
                doc.add(qr);
            }

            // ======= Footer (Signature) =======
            Paragraph footer = new Paragraph(
                    "Cachet et Signature du Caïd de Msied",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10)
            );
            footer.setSpacingBefore(40f);
            footer.setAlignment(Element.ALIGN_LEFT);
            doc.add(footer);

            doc.close();
            writer.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erreur génération certificat de vie", e);
        }
    }

    private static java.awt.Image toImage(com.google.zxing.common.BitMatrix matrix) {
        int w = matrix.getWidth(), h = matrix.getHeight();
        var image = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < w; x++)
            for (int y = 0; y < h; y++)
                image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
        return image;
    }
}