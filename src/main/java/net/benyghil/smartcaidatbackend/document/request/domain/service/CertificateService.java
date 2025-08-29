package net.benyghil.smartcaidatbackend.document.request.domain.service;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;

@Service
public class CertificateService {

    public byte[] generateLifeCertificate(Citizen citizen) {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream content = new PDPageContentStream(doc, page);

            // ---- Header ----
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 14);
            content.newLineAtOffset(200, 800);
            content.showText("ROYAUME DU MAROC");
            content.endText();

            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 12);
            content.newLineAtOffset(180, 780);
            content.showText("Province de Tan-Tan");
            content.endText();

            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 12);
            content.newLineAtOffset(160, 760);
            content.showText("Cercle de Msied - Caïdat de Msied");
            content.endText();

            // ---- Title ----
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 16);
            content.newLineAtOffset(230, 720);
            content.showText("CERTIFICAT DE VIE");
            content.endText();

            // ---- Body ----
            content.beginText();
            content.setFont(PDType1Font.HELVETICA, 12);
            content.setLeading(18f);
            content.newLineAtOffset(80, 670);

            content.showText("Le Caïd de la Caïdat de Msied, Cercle de Msied, Province de Tan-Tan,");
            content.newLine();
            content.showText("certifie que :");
            content.newLine();
            content.showText("Nom et prénom : " + citizen.getFirstname()+" "+citizen.getLastName());
            content.newLine();
            content.showText("CIN : " + citizen.getCin());
            content.newLine();
            content.showText("Date de naissance : " + citizen.getDateBirth());
            content.newLine();
            content.showText("Adresse : " + citizen.getAddress());
            content.newLine();
            content.newLine();
            content.showText("Est vivant(e) à la date du " + LocalDate.now() + ".");
            content.newLine();
            content.newLine();
            content.showText("En foi de quoi, le présent certificat lui est délivré pour servir et valoir ce que de droit.");
            content.newLine();
            content.newLine();
            content.showText("Fait à Msied, le " + LocalDate.now());
            content.endText();

            // ---- Footer: Signature ----
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 12);
            content.newLineAtOffset(350, 200);
            content.showText("Cachet et Signature");
            content.endText();

            content.close();

            doc.save(baos);
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la génération du certificat", e);
        }
    }
}