package com.example.backend.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    public void posaljiResetLozinke(String naEmail, String resetLink) {
        SimpleMailMessage poruka = new SimpleMailMessage();
        poruka.setTo(naEmail);
        poruka.setSubject("Printing House - Resetovanje lozinke");
        poruka.setText(
            "Zdravo,\n\n" +
            "Primili smo zahtev za resetovanje lozinke za vaš nalog.\n" +
            "Kliknite na link ispod da postavite novu lozinku (link važi 30 minuta):\n\n" +
            resetLink + "\n\n" +
            "Ako niste vi tražili resetovanje, ignorišite ovaj mejl.\n\n" +
            "Printing House tim"
        );
        mailSender.send(poruka);
    }
}