package com.example.backend.controllers;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend.db.dao.KategorijaRepo;
import com.example.backend.db.dao.PotkategorijaRepo;
import com.example.backend.db.dao.ProizvodRepo;
import com.example.backend.models.Kategorija;
import com.example.backend.models.Message;
import com.example.backend.models.Potkategorija;
import com.example.backend.models.Proizvod;
import com.example.backend.models.dto.ProizvodJsonDto;
import com.example.backend.models.dto.UslugaStampeJsonDto;
import com.example.backend.models.dto.UvozProizvodaDto;
import com.example.backend.util.FileUploadUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/proizvodi")
@CrossOrigin(origins = "http://localhost:4200/")
public class ProizvodController {

    private final ProizvodRepo repo = new ProizvodRepo();
    private final KategorijaRepo kategorijaRepo = new KategorijaRepo();
    private final PotkategorijaRepo potkategorijaRepo = new PotkategorijaRepo();

    @GetMapping("/stamparija/{stamparijaId}")
    public ResponseEntity<?> getPoStampariji(@PathVariable int stamparijaId) {
        return ResponseEntity.ok(repo.getPoStampariji(stamparijaId));
    }

    @PostMapping(value = "/dodaj", consumes = "multipart/form-data")
    public ResponseEntity<?> dodaj(
            @RequestParam String sifra,
            @RequestParam String naziv,
            @RequestParam(required = false) String opis,
            @RequestParam int potkategorijaId,
            @RequestParam int stamparijaId,
            @RequestParam java.math.BigDecimal jedinicnaCena,
            @RequestParam int kolicinaNaLageru,
            @RequestParam(required = false) String boje, // csv: "Bela,Crna,Plava"
            @RequestParam(required = false) MultipartFile slika
    ) {
        if (naziv == null || naziv.isBlank() || jedinicnaCena == null) {
            return ResponseEntity.badRequest().body(new Message("Naziv i cena su obavezni."));
        }

        String imeSlike;
        try {
            imeSlike = FileUploadUtil.saveProductImage(slika);
        } catch (IllegalArgumentException | IOException e) {
            return ResponseEntity.badRequest().body(new Message(e.getMessage()));
        }

        Proizvod p = new Proizvod();
        p.setSifra(sifra);
        p.setNaziv(naziv);
        p.setOpis(opis);
        p.setPotkategorijaId(potkategorijaId);
        p.setStamparijaId(stamparijaId);
        p.setJedinicnaCena(jedinicnaCena);
        p.setKolicinaNaLageru(kolicinaNaLageru);
        p.setSlikaUrl(imeSlike);

        int noviId = repo.dodaj(p);
        if (noviId == 0) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri dodavanju proizvoda."));
        }

        if (boje != null && !boje.isBlank()) {
            for (String boja : boje.split(",")) {
                if (!boja.trim().isEmpty()) {
                    repo.dodajBoju(noviId, boja.trim());
                }
            }
        }

        return ResponseEntity.ok(new Message("Proizvod je uspešno dodat."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> obrisi(@PathVariable int id) {
        boolean uspesno = repo.obrisi(id);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri brisanju."));
        return ResponseEntity.ok(new Message("Proizvod je uspešno obrisan."));
    }

    @PostMapping(value = "/uvoz-json", consumes = "multipart/form-data")
    public ResponseEntity<?> uvozIzJson(
            @RequestParam int stamparijaId,
            @RequestParam MultipartFile jsonFajl
    ) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            UvozProizvodaDto dto = mapper.readValue(jsonFajl.getInputStream(), UvozProizvodaDto.class);

            if (dto.getProizvodi() == null || dto.getProizvodi().isEmpty()) {
                return ResponseEntity.badRequest().body(new Message("JSON fajl ne sadrži nijedan proizvod."));
            }

            int brojUvezenih = 0;
            for (ProizvodJsonDto pj : dto.getProizvodi()) {

                int potkategorijaId = pronadjiIliKreirajPotkategoriju(pj.getKategorija(), pj.getPotkategorija());

                Proizvod p = new Proizvod();
                p.setSifra(pj.getSifra());
                p.setNaziv(pj.getNaziv());
                p.setOpis(pj.getOpis());
                p.setPotkategorijaId(potkategorijaId);
                p.setStamparijaId(stamparijaId);
                p.setJedinicnaCena(pj.getJedinicnaCena());
                p.setKolicinaNaLageru(pj.getKolicinaNaLageru());
                p.setSlikaUrl(null); // JSON nema stvarne fajlove slika, samo URL string koji ignorisemo

                int noviId = repo.dodaj(p);
                if (noviId == 0) continue;

                if (pj.getDostupneBoje() != null) {
                    for (String boja : pj.getDostupneBoje()) {
                        repo.dodajBoju(noviId, boja);
                    }
                }

                if (pj.getUslugeStampe() != null) {
                    for (UslugaStampeJsonDto u : pj.getUslugeStampe()) {
                        repo.dodajUslugu(noviId, u.getTipStampe(), u.getDodatnaCenaPoKomadu(),
                                u.getMaxSirinaMm(), u.getMaxVisinaMm());
                    }
                }

                brojUvezenih++;
            }

            return ResponseEntity.ok(new Message("Uspešno uvezeno " + brojUvezenih + " od " + dto.getProizvodi().size() + " proizvoda."));

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new Message("Fajl nije validan JSON ili je oštećen."));
        }
    }

    // Pronalazi potkategoriju po nazivu (i nazivu roditeljske kategorije);
    // ako kategorija ili potkategorija ne postoje, kreira ih automatski.
    private int pronadjiIliKreirajPotkategoriju(String nazivKategorije, String nazivPotkategorije) {
        List<Kategorija> kategorije = kategorijaRepo.getSve();
        Integer kategorijaId = null;
        for (Kategorija k : kategorije) {
            if (k.getNaziv().equalsIgnoreCase(nazivKategorije)) {
                kategorijaId = k.getId();
                break;
            }
        }
        if (kategorijaId == null) {
            kategorijaRepo.dodaj(new Kategorija(0, nazivKategorije));
            for (Kategorija k : kategorijaRepo.getSve()) {
                if (k.getNaziv().equalsIgnoreCase(nazivKategorije)) {
                    kategorijaId = k.getId();
                    break;
                }
            }
        }

        List<Potkategorija> potkategorije = potkategorijaRepo.getPoKategoriji(kategorijaId);
        for (Potkategorija pk : potkategorije) {
            if (pk.getNaziv().equalsIgnoreCase(nazivPotkategorije)) {
                return pk.getId();
            }
        }

        potkategorijaRepo.dodaj(new Potkategorija(0, nazivPotkategorije, kategorijaId));
        for (Potkategorija pk : potkategorijaRepo.getPoKategoriji(kategorijaId)) {
            if (pk.getNaziv().equalsIgnoreCase(nazivPotkategorije)) {
                return pk.getId();
            }
        }
        return 0;
    }


    @GetMapping("/pretraga")
    public ResponseEntity<?> pretraga(
            @RequestParam(required = false) String tekst,
            @RequestParam(required = false) Integer kategorijaId,
            @RequestParam(required = false) Integer potkategorijaId,
            @RequestParam(required = false) java.math.BigDecimal cenaOd,
            @RequestParam(required = false) java.math.BigDecimal cenaDo,
            @RequestParam(required = false) String sortiranje
    ) {
        return ResponseEntity.ok(repo.pretraga(tekst, kategorijaId, potkategorijaId, cenaOd, cenaDo, sortiranje));
    }

    @GetMapping("/detalji/{id}")
    public ResponseEntity<?> detalji(@PathVariable int id) {
        Proizvod p = repo.getById(id);
        if (p == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(p);
    }

    @GetMapping("/top")
    public ResponseEntity<?> top(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(repo.getTop(limit));
    }


    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<?> izmeni(
            @PathVariable int id,
            @RequestParam String sifra,
            @RequestParam String naziv,
            @RequestParam(required = false) String opis,
            @RequestParam int potkategorijaId,
            @RequestParam java.math.BigDecimal jedinicnaCena,
            @RequestParam int kolicinaNaLageru,
            @RequestParam(required = false) String boje
    ) {
        Proizvod p = new Proizvod();
        p.setId(id);
        p.setSifra(sifra);
        p.setNaziv(naziv);
        p.setOpis(opis);
        p.setPotkategorijaId(potkategorijaId);
        p.setJedinicnaCena(jedinicnaCena);
        p.setKolicinaNaLageru(kolicinaNaLageru);

        boolean uspesno = repo.izmeni(p);
        if (!uspesno) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri izmeni proizvoda."));
        }

        repo.obrisiSveBoje(id);
        if (boje != null && !boje.isBlank()) {
            for (String boja : boje.split(",")) {
                if (!boja.trim().isEmpty()) {
                    repo.dodajBoju(id, boja.trim());
                }
            }
        }

        return ResponseEntity.ok(new Message("Proizvod je uspešno izmenjen."));
    }
}