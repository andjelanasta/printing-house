package com.example.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.KomentarRepo;
import com.example.backend.models.Komentar;
import com.example.backend.models.Message;

@RestController
@RequestMapping("/komentari")
@CrossOrigin(origins = "http://localhost:4200/")
public class KomentarController {

    private final KomentarRepo repo = new KomentarRepo();

    @GetMapping("/proizvod/{proizvodId}")
    public ResponseEntity<?> getPoProizvodu(@PathVariable int proizvodId) {
        return ResponseEntity.ok(repo.getPoProizvodu(proizvodId));
    }

    @PostMapping
    public ResponseEntity<?> dodaj(@RequestBody Komentar k) {
        if (k.getTekst() == null || k.getTekst().isBlank()) {
            return ResponseEntity.badRequest().body(new Message("Komentar ne sme biti prazan."));
        }
        boolean uspesno = repo.dodaj(k);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri dodavanju komentara."));
        return ResponseEntity.ok(new Message("Komentar je dodat."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> obrisi(@PathVariable int id) {
        boolean uspesno = repo.obrisi(id);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri brisanju."));
        return ResponseEntity.ok(new Message("Komentar je obrisan."));
    }
}