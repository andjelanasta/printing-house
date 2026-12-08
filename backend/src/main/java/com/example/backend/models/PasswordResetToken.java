package com.example.backend.models;

import java.time.LocalDateTime;

public class PasswordResetToken {

    private int id;
    private String token;
    private int korisnikId;
    private LocalDateTime datumIsteka;
    private boolean iskoriscen;

    public PasswordResetToken() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getKorisnikId() {
        return korisnikId;
    }

    public void setKorisnikId(int korisnikId) {
        this.korisnikId = korisnikId;
    }

    public LocalDateTime getDatumIsteka() {
        return datumIsteka;
    }

    public void setDatumIsteka(LocalDateTime datumIsteka) {
        this.datumIsteka = datumIsteka;
    }

    public boolean isIskoriscen() {
        return iskoriscen;
    }

    public void setIskoriscen(boolean iskoriscen) {
        this.iskoriscen = iskoriscen;
    }

    
}