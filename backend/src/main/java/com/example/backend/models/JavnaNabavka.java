package com.example.backend.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class JavnaNabavka {

    private int id;
    private int klijentId;
    private String nazivKlijenta; // izvedeno
    private LocalDateTime datumOtvaranja;
    private LocalDateTime datumZatvaranja;
    private String status;
    private Integer stamparijaPobednikId;
    private String nazivPobednika; // izvedeno
    private Integer fakturaId;
    private List<StavkaNabavke> stavke;

    private java.math.BigDecimal mojaPonuda; // popunjava se samo kad stampar gleda listu, "moja" ponuda za tu nabavku


    public JavnaNabavka() {}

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

    public String getNazivKlijenta() {
        return nazivKlijenta;
    }

    public void setNazivKlijenta(String nazivKlijenta) {
        this.nazivKlijenta = nazivKlijenta;
    }

    public LocalDateTime getDatumOtvaranja() {
        return datumOtvaranja;
    }

    public void setDatumOtvaranja(LocalDateTime datumOtvaranja) {
        this.datumOtvaranja = datumOtvaranja;
    }

    public LocalDateTime getDatumZatvaranja() {
        return datumZatvaranja;
    }

    public void setDatumZatvaranja(LocalDateTime datumZatvaranja) {
        this.datumZatvaranja = datumZatvaranja;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getStamparijaPobednikId() {
        return stamparijaPobednikId;
    }

    public void setStamparijaPobednikId(Integer stamparijaPobednikId) {
        this.stamparijaPobednikId = stamparijaPobednikId;
    }

    public String getNazivPobednika() {
        return nazivPobednika;
    }

    public void setNazivPobednika(String nazivPobednika) {
        this.nazivPobednika = nazivPobednika;
    }

    public Integer getFakturaId() {
        return fakturaId;
    }

    public void setFakturaId(Integer fakturaId) {
        this.fakturaId = fakturaId;
    }

    public List<StavkaNabavke> getStavke() {
        return stavke;
    }

    public void setStavke(List<StavkaNabavke> stavke) {
        this.stavke = stavke;
    }

    public java.math.BigDecimal getMojaPonuda() {
        return mojaPonuda;
    }

    public void setMojaPonuda(java.math.BigDecimal mojaPonuda) {
        this.mojaPonuda = mojaPonuda;
    }

    
}