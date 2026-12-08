package com.example.backend.controllers;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.FakturaRepo;
import com.example.backend.models.Faktura;
import com.example.backend.models.Message;
import com.example.backend.models.StavkaFakture;

@RestController
@RequestMapping("/fakture")
@CrossOrigin(origins = "http://localhost:4200/")
public class FakturaController {

    private final FakturaRepo repo = new FakturaRepo();

    // Klijent salje NARUDZBINU ZA JEDNU STAMPARIJU odjednom
    // (frontend deli korpu po stampariji pre slanja, pa poziva ovo jednom po grupi)
    @PostMapping("/poruci")
    public ResponseEntity<?> poruci(@RequestBody Faktura zahtev) {
        if (zahtev.getStavke() == null || zahtev.getStavke().isEmpty()) {
            return ResponseEntity.badRequest().body(new Message("Faktura mora imati bar jednu stavku."));
        }

        BigDecimal ukupno = BigDecimal.ZERO;
        for (StavkaFakture s : zahtev.getStavke()) {
            ukupno = ukupno.add(s.getUkupnaCenaStavke());
        }
        zahtev.setUkupanIznos(ukupno);

        int fakturaId = repo.kreirajFakturu(zahtev);
        if (fakturaId == 0) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri kreiranju narudžbine."));
        }

        for (StavkaFakture s : zahtev.getStavke()) {
            s.setFakturaId(fakturaId);
            repo.dodajStavku(s);
        }

        return ResponseEntity.ok(new Message("Narudžbina je uspešno kreirana."));
    }

    @GetMapping("/klijent/{klijentId}")
    public ResponseEntity<?> getPoKlijentu(@PathVariable int klijentId) {
        return ResponseEntity.ok(repo.getPoKlijentu(klijentId));
    }

    @GetMapping("/stamparija/{stamparijaId}")
    public ResponseEntity<?> getPoStampariji(@PathVariable int stamparijaId) {
        return ResponseEntity.ok(repo.getPoStampariji(stamparijaId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> promeniStatus(@PathVariable int id, @RequestParam String status) {
        List<String> dozvoljeni = List.of("NARUCENO", "PLACENO", "U_STAMPI", "ISPORUCENO", "PRIMLJENO", "OTKAZANO");
        if (!dozvoljeni.contains(status)) {
            return ResponseEntity.badRequest().body(new Message("Nevalidan status."));
        }
        boolean uspesno = repo.promeniStatus(id, status);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri promeni statusa."));
        return ResponseEntity.ok(new Message("Status je promenjen."));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> preuzmiPdf(@PathVariable int id) {
        Faktura f = repo.getById(id);
        if (f == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] pdf = com.example.backend.util.PdfService.generisiFakturu(f);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "faktura-" + id + ".pdf");

            return ResponseEntity.ok().headers(headers).body(pdf);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}