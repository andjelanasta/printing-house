package com.example.backend.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend.db.dao.KorisnikRepo;
import com.example.backend.models.Korisnik;
import com.example.backend.models.Message;
import com.example.backend.util.FileUploadUtil;
import com.example.backend.util.GeocodingService;
import com.example.backend.util.PasswordUtil;
import com.example.backend.util.ValidationUtil;

import java.io.IOException;

@RestController
@RequestMapping("/korisnici")
@CrossOrigin(origins = "http://localhost:4200/")
public class KorisnikController {

    private final GeocodingService geocodingService;

    public KorisnikController(GeocodingService geocodingService) {
        this.geocodingService = geocodingService;
    }

    private final KorisnikRepo repo = new KorisnikRepo();
    //responseEntity omogucava da kontrolisem http status, sam body, eventualno http headere
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Korisnik podaci) {
        Korisnik k = repo.login(podaci.getKorisnickoIme(), podaci.getLozinka());
        if (k == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new Message("Pogrešno korisničko ime, lozinka, ili nalog čeka odobrenje."));
        }

        // Po tekstu projekta: pri prijavi stampara, proveravamo da li ima isteklih licitacija
        if ("STAMPAR".equals(k.getTipKorisnika()) || "KLIJENT_PRAVNO".equals(k.getTipKorisnika())) {
            com.example.backend.util.LicitacijaService.obradiIstekleNabavke();
        }

        k.setLozinka(null);
        return ResponseEntity.ok(k);
    }

    @PostMapping(value = "/registracija-fizicko", consumes = "multipart/form-data")
    public ResponseEntity<?> registracijaFizickoLice(
            @RequestParam String korisnickoIme,
            @RequestParam String lozinka,
            @RequestParam String ime,
            @RequestParam String prezime,
            @RequestParam(required = false) String telefon,
            @RequestParam String email,
            @RequestParam(required = false) MultipartFile profilnaSlika
    ) {
        if (!ValidationUtil.isValidPassword(lozinka)) {
            return ResponseEntity.badRequest().body(new Message(
                "Lozinka mora imati 8-12 karaktera, poceti slovom, i sadrzati veliko slovo, broj i specijalni karakter."));
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return ResponseEntity.badRequest().body(new Message("Nevalidna email adresa."));
        }
        if (repo.existsByKorisnickoIme(korisnickoIme)) {
            return ResponseEntity.badRequest().body(new Message("Korisničko ime već postoji."));
        }
        if (repo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(new Message("Email adresa je već u upotrebi."));
        }

        String imeSlike;
        try {
            imeSlike = FileUploadUtil.saveProfileImage(profilnaSlika);
        } catch (IllegalArgumentException | IOException e) {
            return ResponseEntity.badRequest().body(new Message(e.getMessage()));
        }

        Korisnik k = new Korisnik();
        k.setKorisnickoIme(korisnickoIme);
        k.setLozinka(PasswordUtil.hash(lozinka));
        k.setIme(ime);
        k.setPrezime(prezime);
        k.setTelefon(telefon);
        k.setEmail(email);
        k.setProfilnaSlika(imeSlike);

        boolean uspesno = repo.registrujKlijentaFizickoLice(k);
        if (!uspesno) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri registraciji."));
        }
        return ResponseEntity.ok(new Message("Zahtev za registraciju je poslat. Čeka se odobrenje administratora."));
    }

    @PostMapping(value = "/registracija-pravno-lice", consumes = "multipart/form-data")
    public ResponseEntity<?> registracijaPravnoLice(
            @RequestParam String korisnickoIme,
            @RequestParam String lozinka,
            @RequestParam String ime,
            @RequestParam String prezime,
            @RequestParam(required = false) String telefon,
            @RequestParam String email,
            @RequestParam String tipKorisnika, // "KLIJENT_PRAVNO" ili "STAMPAR"
            @RequestParam String nazivInstitucije,
            @RequestParam String adresa,
            @RequestParam String maticniBroj,
            @RequestParam String pib,
            @RequestParam(required = false) MultipartFile profilnaSlika
    ) {
        if (!tipKorisnika.equals("KLIJENT_PRAVNO") && !tipKorisnika.equals("STAMPAR")) {
            return ResponseEntity.badRequest().body(new Message("Nevalidan tip korisnika."));
        }
        if (!ValidationUtil.isValidPassword(lozinka)) {
            return ResponseEntity.badRequest().body(new Message(
                "Lozinka mora imati 8-12 karaktera, poceti slovom, i sadrzati veliko slovo, broj i specijalni karakter."));
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return ResponseEntity.badRequest().body(new Message("Nevalidna email adresa."));
        }
        if (maticniBroj == null || !maticniBroj.matches("\\d{8}")) {
            return ResponseEntity.badRequest().body(new Message("Matični broj mora imati tačno 8 cifara."));
        }
        if (pib == null || !pib.matches("\\d{9}")) {
            return ResponseEntity.badRequest().body(new Message("PIB mora imati tačno 9 cifara."));
        }
        if (repo.existsByKorisnickoIme(korisnickoIme)) {
            return ResponseEntity.badRequest().body(new Message("Korisničko ime već postoji."));
        }
        if (repo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(new Message("Email adresa je već u upotrebi."));
        }
        if (repo.existsByMaticniBroj(maticniBroj)) {
            return ResponseEntity.badRequest().body(new Message("Matični broj je već registrovan."));
        }
        if (repo.existsByPib(pib)) {
            return ResponseEntity.badRequest().body(new Message("PIB je već registrovan."));
        }

        String imeSlike;
        try {
            imeSlike = FileUploadUtil.saveProfileImage(profilnaSlika);
        } catch (IllegalArgumentException | IOException e) {
            return ResponseEntity.badRequest().body(new Message(e.getMessage()));
        }

        Korisnik k = new Korisnik();
        k.setKorisnickoIme(korisnickoIme);
        k.setLozinka(PasswordUtil.hash(lozinka));
        k.setIme(ime);
        k.setPrezime(prezime);
        k.setTelefon(telefon);
        k.setEmail(email);
        k.setProfilnaSlika(imeSlike);
        k.setTipKorisnika(tipKorisnika);
        k.setNazivInstitucije(nazivInstitucije);
        k.setAdresa(adresa);
        k.setMaticniBroj(maticniBroj);
        k.setPib(pib);



        double[] koordinate = geocodingService.geokodirajAdresu(adresa);
        if (koordinate != null) {
            k.setLatitude(koordinate[0]);
            k.setLongitude(koordinate[1]);
        }

        boolean uspesno = repo.registrujPravnoLiceIliStampara(k);
        if (!uspesno) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri registraciji."));
        }
        return ResponseEntity.ok(new Message("Zahtev za registraciju je poslat. Čeka se odobrenje administratora."));
    }

    @GetMapping("/top-stamparije")
    public ResponseEntity<?> topStamparije() {
        return ResponseEntity.ok(repo.getTopStamparije(5));
    }

    @GetMapping("/na-cekanju")
    public ResponseEntity<?> getNaCekanju() {
        return ResponseEntity.ok(repo.getNaCekanju());
    }

    @GetMapping("/svi")
    public ResponseEntity<?> getSve() {
        return ResponseEntity.ok(repo.getSveOsimAdmina());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> promeniStatus(@PathVariable int id, @RequestParam String status) {
        java.util.List<String> dozvoljeni = java.util.List.of("NA_CEKANJU", "ODOBREN", "ODBIJEN");
        if (!dozvoljeni.contains(status)) {
            return ResponseEntity.badRequest().body(new Message("Nevalidan status."));
        }
        boolean uspesno = repo.promeniStatus(id, status);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri promeni statusa."));
        return ResponseEntity.ok(new Message("Status korisnika je promenjen."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> obrisi(@PathVariable int id) {
        boolean uspesno = repo.obrisiKorisnika(id);
        if (!uspesno) return ResponseEntity.internalServerError().body(new Message("Greška pri brisanju."));
        return ResponseEntity.ok(new Message("Korisnik je obrisan."));
    }

    @PutMapping("/{id}/profil")
    public ResponseEntity<?> izmeniProfil(@PathVariable int id, @RequestBody Korisnik podaci) {
        if (!ValidationUtil.isValidEmail(podaci.getEmail())) {
            return ResponseEntity.badRequest().body(new Message("Nevalidna email adresa."));
        }

        Korisnik saIstimEmailom = repo.getByEmail(podaci.getEmail());
        if (saIstimEmailom != null && saIstimEmailom.getId() != id) {
            return ResponseEntity.badRequest().body(new Message("Email adresa je već u upotrebi."));
        }

        podaci.setId(id);

        if (podaci.getAdresa() != null && !podaci.getAdresa().isBlank()) {
            double[] koordinate = geocodingService.geokodirajAdresu(podaci.getAdresa());
            if (koordinate != null) {
                podaci.setLatitude(koordinate[0]);
                podaci.setLongitude(koordinate[1]);
            }
        }

        boolean uspesno = repo.izmeniProfil(podaci);
        if (!uspesno) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri izmeni profila."));
        }
        return ResponseEntity.ok(new Message("Profil je uspešno izmenjen."));
    }

    @PostMapping(value = "/{id}/profilna-slika", consumes = "multipart/form-data")
    public ResponseEntity<?> izmeniProfilnuSliku(@PathVariable int id, @RequestParam MultipartFile slika) {
        String imeSlike;
        try {
            imeSlike = FileUploadUtil.saveProfileImage(slika);
        } catch (IllegalArgumentException | IOException e) {
            return ResponseEntity.badRequest().body(new Message(e.getMessage()));
        }
        boolean uspesno = repo.izmeniProfilnuSliku(id, imeSlike);
        if (!uspesno) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri izmeni slike."));
        }
        return ResponseEntity.ok(new Message("Profilna slika je izmenjena."));
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable int id) {
        Korisnik k = repo.getById(id);
        if (k == null) return ResponseEntity.notFound().build();
        k.setLozinka(null);
        return ResponseEntity.ok(k);
    }
}