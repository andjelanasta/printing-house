package com.example.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.OcenaRepo;
import com.example.backend.db.dao.ProizvodRepo;
import com.example.backend.models.Message;

@RestController
@RequestMapping("/ocene")
@CrossOrigin(origins = "http://localhost:4200/")
public class OcenaController {

    private final OcenaRepo repo = new OcenaRepo();
    private final ProizvodRepo proizvodRepo = new ProizvodRepo();

    @GetMapping("/moja/{proizvodId}/{klijentId}")
    public ResponseEntity<?> getMojaOcena(@PathVariable int proizvodId, @PathVariable int klijentId) {
        String tip = repo.getOcenaKlijenta(proizvodId, klijentId);
        return ResponseEntity.ok(tip); // vraca "LIKE", "DISLIKE" ili null
    }

    @GetMapping("/broj/{proizvodId}")
    public ResponseEntity<?> getBrojOcena(@PathVariable int proizvodId) {
        return ResponseEntity.ok(new int[] {
            proizvodRepo.getBrojLajkova(proizvodId),
            proizvodRepo.getBrojDislajkova(proizvodId)
        });
    }

    @PostMapping("/postavi")
    public ResponseEntity<?> postaviOcenu(
            @RequestParam int proizvodId,
            @RequestParam int klijentId,
            @RequestParam String tip
    ) {
        if (!tip.equals("LIKE") && !tip.equals("DISLIKE")) {
            return ResponseEntity.badRequest().body(new Message("Nevalidan tip ocene."));
        }

        String postojeca = repo.getOcenaKlijenta(proizvodId, klijentId);
        if (tip.equals(postojeca)) {
            // klijent je kliknuo isto dugme drugi put - skidamo ocenu (toggle ponasanje)
            repo.obrisiOcenu(proizvodId, klijentId);
            return ResponseEntity.ok(new Message("Ocena je uklonjena."));
        }

        repo.postaviOcenu(proizvodId, klijentId, tip);
        return ResponseEntity.ok(new Message("Ocena je sačuvana."));
    }
}