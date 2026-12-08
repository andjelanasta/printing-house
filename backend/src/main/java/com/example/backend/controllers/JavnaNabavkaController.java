package com.example.backend.controllers;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.JavnaNabavkaRepo;
import com.example.backend.models.JavnaNabavka;
import com.example.backend.models.Message;
import com.example.backend.models.StavkaNabavke;
import com.example.backend.models.dto.StavkaPonudeDto;

@RestController
@RequestMapping("/javne-nabavke")
@CrossOrigin(origins = "http://localhost:4200/")
public class JavnaNabavkaController {

    private final JavnaNabavkaRepo repo = new JavnaNabavkaRepo();

    @PostMapping("/kreiraj")
    public ResponseEntity<?> kreiraj(@RequestBody JavnaNabavka zahtev) {
        if (zahtev.getStavke() == null || zahtev.getStavke().isEmpty()) {
            return ResponseEntity.badRequest().body(new Message("Nabavka mora imati bar jednu traženu stavku."));
        }

        // rok trajanja licitacije: 10 minuta od trenutka otvaranja
        zahtev.setDatumZatvaranja(LocalDateTime.now().plusMinutes(10));

        int nabavkaId = repo.kreiraj(zahtev);
        if (nabavkaId == 0) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri kreiranju nabavke."));
        }

        for (StavkaNabavke s : zahtev.getStavke()) {
            repo.dodajStavku(nabavkaId, s.getNazivProizvoda(), s.getKolicina());
        }

        return ResponseEntity.ok(new Message("Javna nabavka je uspešno otvorena. Traje 10 minuta."));
    }

    @GetMapping("/klijent/{klijentId}")
    public ResponseEntity<?> getPoKlijentu(@PathVariable int klijentId) {
        return ResponseEntity.ok(repo.getPoKlijentu(klijentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable int id) {
        JavnaNabavka n = repo.getById(id);
        if (n == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(n);
    }

    @GetMapping("/otvorene")
    public ResponseEntity<?> getOtvorene() {
        return ResponseEntity.ok(repo.getOtvorene());
    }

    private final com.example.backend.db.dao.PonudaRepo ponudaRepo = new com.example.backend.db.dao.PonudaRepo();

    @PostMapping("/{nabavkaId}/ponuda")
    public ResponseEntity<?> posaljiPonudu(
            @PathVariable int nabavkaId,
            @RequestParam int stamparijaId,
            @RequestBody List<StavkaPonudeDto> stavke
    ) {
        JavnaNabavka nabavka = repo.getById(nabavkaId);
        if (nabavka == null) {
            return ResponseEntity.notFound().build();
        }
        if (!"OTVORENA".equals(nabavka.getStatus())) {
            return ResponseEntity.badRequest().body(new Message("Ova nabavka više nije otvorena."));
        }
        if (ponudaRepo.vecPoslataPonuda(nabavkaId, stamparijaId)) {
            return ResponseEntity.badRequest().body(new Message("Već ste poslali ponudu za ovu nabavku."));
        }

        java.math.BigDecimal ukupno = java.math.BigDecimal.ZERO;
        for (StavkaPonudeDto s : stavke) {
            ukupno = ukupno.add(s.getCenaPoKomadu().multiply(java.math.BigDecimal.valueOf(s.getKolicina())));
        }

        int ponudaId = ponudaRepo.posaljiPonudu(nabavkaId, stamparijaId, ukupno);
        for (StavkaPonudeDto s : stavke) {
            ponudaRepo.dodajStavkuPonude(ponudaId, s.getStavkaNabavkeId(), s.getCenaPoKomadu());
        }

        return ResponseEntity.ok(new Message("Ponuda je uspešno poslata."));
    }

    @GetMapping("/moja-ponuda/{nabavkaId}/{stamparijaId}")
    public ResponseEntity<?> getMojaPonuda(@PathVariable int nabavkaId, @PathVariable int stamparijaId) {
        return ResponseEntity.ok(ponudaRepo.getMojaPonuda(nabavkaId, stamparijaId));
    }
}