package com.example.backend.models.dto;

public class StatistikaDto {
    private int ukupnoKorisnika;
    private int brojKlijenataFizicka;
    private int brojKlijenataPravna;
    private int brojStamparija;
    private int brojProizvoda;
    private int brojNarudzbina;
    private java.math.BigDecimal ukupanPromet;
    public int getUkupnoKorisnika() {
        return ukupnoKorisnika;
    }
    public void setUkupnoKorisnika(int ukupnoKorisnika) {
        this.ukupnoKorisnika = ukupnoKorisnika;
    }
    public int getBrojKlijenataFizicka() {
        return brojKlijenataFizicka;
    }
    public void setBrojKlijenataFizicka(int brojKlijenataFizicka) {
        this.brojKlijenataFizicka = brojKlijenataFizicka;
    }
    public int getBrojKlijenataPravna() {
        return brojKlijenataPravna;
    }
    public void setBrojKlijenataPravna(int brojKlijenataPravna) {
        this.brojKlijenataPravna = brojKlijenataPravna;
    }
    public int getBrojStamparija() {
        return brojStamparija;
    }
    public void setBrojStamparija(int brojStamparija) {
        this.brojStamparija = brojStamparija;
    }
    public int getBrojProizvoda() {
        return brojProizvoda;
    }
    public void setBrojProizvoda(int brojProizvoda) {
        this.brojProizvoda = brojProizvoda;
    }
    public int getBrojNarudzbina() {
        return brojNarudzbina;
    }
    public void setBrojNarudzbina(int brojNarudzbina) {
        this.brojNarudzbina = brojNarudzbina;
    }
    public java.math.BigDecimal getUkupanPromet() {
        return ukupanPromet;
    }
    public void setUkupanPromet(java.math.BigDecimal ukupanPromet) {
        this.ukupanPromet = ukupanPromet;
    }

    
}