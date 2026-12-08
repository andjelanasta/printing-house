package com.example.backend.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

import com.example.backend.models.Faktura;
import com.example.backend.models.StavkaFakture;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfWriter;

public class PdfService {

    public static byte[] generisiFakturu(Faktura f) throws DocumentException {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Font naslovFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font podnaslovFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
        Font zaglavljeTabele = new Font(Font.HELVETICA, 10, Font.BOLD);
        Font tekstTabele = new Font(Font.HELVETICA, 10, Font.NORMAL);

        // Naslov
        Paragraph naslov = new Paragraph("FAKTURA #" + f.getId(), naslovFont);
        naslov.setAlignment(Element.ALIGN_CENTER);
        document.add(naslov);
        document.add(Chunk.NEWLINE);

        // Osnovni podaci
        DateTimeFormatter formatDatuma = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        document.add(new Paragraph("Datum: " + (f.getDatum() != null ? f.getDatum().format(formatDatuma) : "-"), podnaslovFont));
        document.add(new Paragraph("Status: " + f.getStatus(), podnaslovFont));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Štamparija: " + f.getNazivStamparije(), podnaslovFont));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Klijent: " + f.getImeKlijenta(), podnaslovFont));
        if (f.getAdresaKlijenta() != null) {
            document.add(new Paragraph("Adresa: " + f.getAdresaKlijenta(), podnaslovFont));
        }
        document.add(new Paragraph("Email: " + f.getEmailKlijenta(), podnaslovFont));
        document.add(Chunk.NEWLINE);

        // Tabela stavki
        PdfPTable tabela = new PdfPTable(5);
        tabela.setWidthPercentage(100);
        tabela.setWidths(new float[] { 3, 1.5f, 2, 1, 1.5f });

        String[] zaglavlja = { "Proizvod", "Boja", "Usluga", "Kol.", "Cena" };
        for (String naziv : zaglavlja) {
            PdfPCell celija = new PdfPCell(new Phrase(naziv, zaglavljeTabele));
            celija.setBackgroundColor(new Color(220, 220, 220));
            celija.setPadding(5);
            tabela.addCell(celija);
        }

        for (StavkaFakture s : f.getStavke()) {
            tabela.addCell(new PdfPCell(new Phrase(s.getNazivProizvoda(), tekstTabele)));
            tabela.addCell(new PdfPCell(new Phrase(s.getBoja() != null ? s.getBoja() : "-", tekstTabele)));
            tabela.addCell(new PdfPCell(new Phrase(s.getNazivUsluge() != null ? s.getNazivUsluge() : "-", tekstTabele)));
            tabela.addCell(new PdfPCell(new Phrase(String.valueOf(s.getKolicina()), tekstTabele)));
            tabela.addCell(new PdfPCell(new Phrase(s.getUkupnaCenaStavke() + " din", tekstTabele)));
        }

        document.add(tabela);
        document.add(Chunk.NEWLINE);

        Paragraph ukupno = new Paragraph("UKUPNO: " + f.getUkupanIznos() + " din", zaglavljeTabele);
        ukupno.setAlignment(Element.ALIGN_RIGHT);
        document.add(ukupno);

        document.close();
        return out.toByteArray();
    }
}