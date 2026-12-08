package com.example.backend.models;

import java.math.BigDecimal;

public class StavkaFakture {

    private int id;
    private int fakturaId;
    private int proizvodId;
    private String nazivProizvoda; // izvedeno, za prikaz
    private int kolicina;
    private String boja;
    private Integer uslugaStampeId;
    private String nazivUsluge; // izvedeno, za prikaz
    private String tekstZaStampu;
    private String slikaZaStampu;
    private BigDecimal cenaPoKomadu;
    private BigDecimal ukupnaCenaStavke;

    public StavkaFakture() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFakturaId() {
        return fakturaId;
    }

    public void setFakturaId(int fakturaId) {
        this.fakturaId = fakturaId;
    }

    public int getProizvodId() {
        return proizvodId;
    }

    public void setProizvodId(int proizvodId) {
        this.proizvodId = proizvodId;
    }

    public String getNazivProizvoda() {
        return nazivProizvoda;
    }

    public void setNazivProizvoda(String nazivProizvoda) {
        this.nazivProizvoda = nazivProizvoda;
    }

    public int getKolicina() {
        return kolicina;
    }

    public void setKolicina(int kolicina) {
        this.kolicina = kolicina;
    }

    public String getBoja() {
        return boja;
    }

    public void setBoja(String boja) {
        this.boja = boja;
    }

    public Integer getUslugaStampeId() {
        return uslugaStampeId;
    }

    public void setUslugaStampeId(Integer uslugaStampeId) {
        this.uslugaStampeId = uslugaStampeId;
    }

    public String getNazivUsluge() {
        return nazivUsluge;
    }

    public void setNazivUsluge(String nazivUsluge) {
        this.nazivUsluge = nazivUsluge;
    }

    public String getTekstZaStampu() {
        return tekstZaStampu;
    }

    public void setTekstZaStampu(String tekstZaStampu) {
        this.tekstZaStampu = tekstZaStampu;
    }

    public String getSlikaZaStampu() {
        return slikaZaStampu;
    }

    public void setSlikaZaStampu(String slikaZaStampu) {
        this.slikaZaStampu = slikaZaStampu;
    }

    public BigDecimal getCenaPoKomadu() {
        return cenaPoKomadu;
    }

    public void setCenaPoKomadu(BigDecimal cenaPoKomadu) {
        this.cenaPoKomadu = cenaPoKomadu;
    }

    public BigDecimal getUkupnaCenaStavke() {
        return ukupnaCenaStavke;
    }

    public void setUkupnaCenaStavke(BigDecimal ukupnaCenaStavke) {
        this.ukupnaCenaStavke = ukupnaCenaStavke;
    }

    
}