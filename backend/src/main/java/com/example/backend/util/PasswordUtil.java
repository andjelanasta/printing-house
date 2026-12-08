package com.example.backend.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    //ovo je za registraciju(hesiramo pre upisa u bazu)
    //i pri loginu(poredimo unetu lozinku sa hes vrednoscu iz baze)
    //nikad ne desifrujemo hes samo proveravamo poklapanje

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    public static String hash(String plainPassword) {
        return encoder.encode(plainPassword);
    }

    public static boolean matches(String plainPassword, String hashedPassword) {
        return encoder.matches(plainPassword, hashedPassword);
    }
    
}
