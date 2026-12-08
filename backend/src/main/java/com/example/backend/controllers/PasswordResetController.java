package com.example.backend.controllers;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.db.dao.KorisnikRepo;
import com.example.backend.db.dao.PasswordResetRepo;
import com.example.backend.models.Korisnik;
import com.example.backend.models.Message;
import com.example.backend.models.PasswordResetToken;
import com.example.backend.util.MailService;
import com.example.backend.util.PasswordUtil;
import com.example.backend.util.ValidationUtil;

@RestController
@RequestMapping("/lozinka")
@CrossOrigin(origins = "http://localhost:4200/")
public class PasswordResetController {

    private final KorisnikRepo korisnikRepo = new KorisnikRepo();
    private final PasswordResetRepo tokenRepo = new PasswordResetRepo();

    private final MailService mailService;

    public PasswordResetController(MailService mailService) {
        this.mailService = mailService;
    }

    @PostMapping("/zaboravljena")
    public ResponseEntity<?> zatraziReset(@RequestParam String email) {
        Korisnik k = korisnikRepo.getByEmail(email);
        if (k == null) {
            // Namerno vracamo istu poruku bez obzira da li email postoji -
            // ne zelimo da napadac moze da "testira" koji email-ovi su registrovani
            return ResponseEntity.ok(new Message("Ako email postoji u sistemu, poslat je link za reset."));
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime istice = LocalDateTime.now().plusMinutes(30);
        tokenRepo.kreirajToken(k.getId(), token, istice);

        String frontendUrl = "http://localhost:4200";
        String resetLink = frontendUrl + "/nova-lozinka?token=" + token;

        try {
            mailService.posaljiResetLozinke(k.getEmail(), resetLink);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(new Message("Greška pri slanju mejla."));
        }

        return ResponseEntity.ok(new Message("Ako email postoji u sistemu, poslat je link za reset."));
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetujLozinku(@RequestParam String token, @RequestParam String novaLozinka) {
        if (!ValidationUtil.isValidPassword(novaLozinka)) {
            return ResponseEntity.badRequest().body(new Message(
                "Lozinka mora imati 8-12 karaktera, poceti slovom, i sadrzati veliko slovo, broj i specijalni karakter."));
        }

        PasswordResetToken t = tokenRepo.getByToken(token);
        if (t == null) {
            return ResponseEntity.badRequest().body(new Message("Nevalidan link za reset lozinke."));
        }
        if (t.isIskoriscen()) {
            return ResponseEntity.badRequest().body(new Message("Ovaj link je već iskorišćen."));
        }
        if (t.getDatumIsteka().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(new Message("Link je istekao. Zatražite novi."));
        }

        boolean uspesno = korisnikRepo.promeniLozinku(t.getKorisnikId(), PasswordUtil.hash(novaLozinka));
        if (!uspesno) {
            return ResponseEntity.internalServerError().body(new Message("Greška pri promeni lozinke."));
        }

        tokenRepo.oznaciIskoriscenim(t.getId());
        return ResponseEntity.ok(new Message("Lozinka je uspešno promenjena. Možete se prijaviti."));
    }
}