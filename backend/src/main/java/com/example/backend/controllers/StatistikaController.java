package com.example.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.FakturaRepo;
import com.example.backend.db.dao.KorisnikRepo;
import com.example.backend.db.dao.ProizvodRepo;
import com.example.backend.models.dto.StatistikaDto;

@RestController
@RequestMapping("/statistika")
@CrossOrigin(origins = "http://localhost:4200/")
public class StatistikaController {

    private final KorisnikRepo korisnikRepo = new KorisnikRepo();
    private final ProizvodRepo proizvodRepo = new ProizvodRepo();
    private final FakturaRepo fakturaRepo = new FakturaRepo();

    @GetMapping("/opsta")
    public ResponseEntity<?> opsta() {
        StatistikaDto s = new StatistikaDto();
        s.setUkupnoKorisnika(korisnikRepo.getUkupanBrojKorisnika());
        s.setBrojKlijenataFizicka(korisnikRepo.getBrojPoTipu("KLIJENT_FIZICKO"));
        s.setBrojKlijenataPravna(korisnikRepo.getBrojPoTipu("KLIJENT_PRAVNO"));
        s.setBrojStamparija(korisnikRepo.getBrojPoTipu("STAMPAR"));
        s.setBrojProizvoda(proizvodRepo.getUkupanBrojProizvoda());
        s.setBrojNarudzbina(fakturaRepo.getUkupanBrojFaktura());
        s.setUkupanPromet(fakturaRepo.getUkupanPromet());
        return ResponseEntity.ok(s);
    }

    @GetMapping("/narudzbine-po-statusu")
    public ResponseEntity<?> narudzbinePoStatusu() {
        return ResponseEntity.ok(fakturaRepo.getBrojPoStatusu());
    }
}