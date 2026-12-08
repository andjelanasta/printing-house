package com.example.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.KategorijaRepo;
import com.example.backend.models.Kategorija;
import com.example.backend.models.Message;

@RestController
@RequestMapping("/kategorije")
@CrossOrigin(origins = "http://localhost:4200/")
public class KategorijaController {

    private final KategorijaRepo repo = new KategorijaRepo();

    @GetMapping
    public ResponseEntity<?> getSve() {
        return ResponseEntity.ok(repo.getSve());
    }

    @PostMapping
    public ResponseEntity<?> dodaj(@RequestBody Kategorija k) {
        if (k.getNaziv() == null || k.getNaziv().isBlank()) {
            return ResponseEntity.badRequest().body(new Message("Naziv kategorije je obavezan."));
        }
        if (repo.postoji(k.getNaziv())) {
            return ResponseEntity.badRequest().body(new Message("Kategorija sa tim nazivom već postoji."));
        }
        boolean uspesno = repo.dodaj(k);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri dodavanju."));
        return ResponseEntity.ok(new Message("Kategorija je uspešno dodata."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> izmeni(@PathVariable int id, @RequestBody Kategorija k) {
        k.setId(id);
        if (k.getNaziv() == null || k.getNaziv().isBlank()) {
            return ResponseEntity.badRequest().body(new Message("Naziv kategorije je obavezan."));
        }
        boolean uspesno = repo.izmeni(k);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri izmeni."));
        return ResponseEntity.ok(new Message("Kategorija je uspešno izmenjena."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> obrisi(@PathVariable int id) {
        boolean uspesno = repo.obrisi(id);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri brisanju (možda ima povezanih potkategorija/proizvoda)."));
        return ResponseEntity.ok(new Message("Kategorija je uspešno obrisana."));
    }
}