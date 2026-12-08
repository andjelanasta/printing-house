package com.example.backend.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Faktura {

    private int id;
    private int klijentId;
    private int stamparijaId;
    private String nazivStamparije; // izvedeno
    private String status;
    private BigDecimal ukupanIznos;
    private LocalDateTime datum;
    private List<StavkaFakture> stavke;
    private String imeKlijenta;
    private String adresaKlijenta;
    private String emailKlijenta;

    public Faktura() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKlijentId() {
        return klijentId;
    }

    public void setKlijentId(int klijentId) {
        this.klijentId = klijentId;
    }

    public int getStamparijaId() {
        return stamparijaId;
    }

    public void setStamparijaId(int stamparijaId) {
        this.stamparijaId = stamparijaId;
    }

    public String getNazivStamparije() {
        return nazivStamparije;
    }

    public void setNazivStamparije(String nazivStamparije) {
        this.nazivStamparije = nazivStamparije;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getUkupanIznos() {
        return ukupanIznos;
    }

    public void setUkupanIznos(BigDecimal ukupanIznos) {
        this.ukupanIznos = ukupanIznos;
    }

    public LocalDateTime getDatum() {
        return datum;
    }

    public void setDatum(LocalDateTime datum) {
        this.datum = datum;
    }

    public List<StavkaFakture> getStavke() {
        return stavke;
    }

    public void setStavke(List<StavkaFakture> stavke) {
        this.stavke = stavke;
    }

    public String getImeKlijenta() {
        return imeKlijenta;
    }

    public void setImeKlijenta(String imeKlijenta) {
        this.imeKlijenta = imeKlijenta;
    }

    public String getAdresaKlijenta() {
        return adresaKlijenta;
    }

    public void setAdresaKlijenta(String adresaKlijenta) {
        this.adresaKlijenta = adresaKlijenta;
    }

    public String getEmailKlijenta() {
        return emailKlijenta;
    }

    public void setEmailKlijenta(String emailKlijenta) {
        this.emailKlijenta = emailKlijenta;
    }

    

    
}