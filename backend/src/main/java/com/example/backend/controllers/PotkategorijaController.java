package com.example.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.PotkategorijaRepo;
import com.example.backend.models.Message;
import com.example.backend.models.Potkategorija;

@RestController
@RequestMapping("/potkategorije")
@CrossOrigin(origins = "http://localhost:4200/")
public class PotkategorijaController {

    private final PotkategorijaRepo repo = new PotkategorijaRepo();

    @GetMapping
    public ResponseEntity<?> getSve() {
        return ResponseEntity.ok(repo.getSve());
    }

    @GetMapping("/po-kategoriji/{kategorijaId}")
    public ResponseEntity<?> getPoKategoriji(@PathVariable int kategorijaId) {
        return ResponseEntity.ok(repo.getPoKategoriji(kategorijaId));
    }

    @PostMapping
    public ResponseEntity<?> dodaj(@RequestBody Potkategorija p) {
        if (p.getNaziv() == null || p.getNaziv().isBlank()) {
            return ResponseEntity.badRequest().body(new Message("Naziv potkategorije je obavezan."));
        }
        if (repo.postoji(p.getNaziv(), p.getKategorijaId())) {
            return ResponseEntity.badRequest().body(new Message("Ta potkategorija već postoji u okviru izabrane kategorije."));
        }
        boolean uspesno = repo.dodaj(p);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri dodavanju."));
        return ResponseEntity.ok(new Message("Potkategorija je uspešno dodata."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> izmeni(@PathVariable int id, @RequestBody Potkategorija p) {
        p.setId(id);
        boolean uspesno = repo.izmeni(p);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri izmeni."));
        return ResponseEntity.ok(new Message("Potkategorija je uspešno izmenjena."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> obrisi(@PathVariable int id) {
        boolean uspesno = repo.obrisi(id);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri brisanju (možda ima povezanih proizvoda)."));
        return ResponseEntity.ok(new Message("Potkategorija je uspešno obrisana."));
    }
}