package com.example.backend.models;

import java.math.BigDecimal;
import java.util.List;

public class Proizvod {

    private int id;
    private String sifra;
    private String naziv;
    private String opis;
    private int potkategorijaId;
    private String nazivPotkategorije; // izvedeno, samo za citanje
    private String nazivKategorije;    // izvedeno, samo za citanje
    private int stamparijaId;
    private BigDecimal jedinicnaCena;
    private int kolicinaNaLageru;
    private String slikaUrl;
    private boolean aktivan = true;

    private List<String> boje;
    private List<UslugaStampe> uslugeStampe;

    public Proizvod() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSifra() {
        return sifra;
    }

    public void setSifra(String sifra) {
        this.sifra = sifra;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public int getPotkategorijaId() {
        return potkategorijaId;
    }

    public void setPotkategorijaId(int potkategorijaId) {
        this.potkategorijaId = potkategorijaId;
    }

    public String getNazivPotkategorije() {
        return nazivPotkategorije;
    }

    public void setNazivPotkategorije(String nazivPotkategorije) {
        this.nazivPotkategorije = nazivPotkategorije;
    }

    public String getNazivKategorije() {
        return nazivKategorije;
    }

    public void setNazivKategorije(String nazivKategorije) {
        this.nazivKategorije = nazivKategorije;
    }

    public int getStamparijaId() {
        return stamparijaId;
    }

    public void setStamparijaId(int stamparijaId) {
        this.stamparijaId = stamparijaId;
    }

    public BigDecimal getJedinicnaCena() {
        return jedinicnaCena;
    }

    public void setJedinicnaCena(BigDecimal jedinicnaCena) {
        this.jedinicnaCena = jedinicnaCena;
    }

    public int getKolicinaNaLageru() {
        return kolicinaNaLageru;
    }

    public void setKolicinaNaLageru(int kolicinaNaLageru) {
        this.kolicinaNaLageru = kolicinaNaLageru;
    }

    public String getSlikaUrl() {
        return slikaUrl;
    }

    public void setSlikaUrl(String slikaUrl) {
        this.slikaUrl = slikaUrl;
    }

    public boolean isAktivan() {
        return aktivan;
    }

    public void setAktivan(boolean aktivan) {
        this.aktivan = aktivan;
    }

    public List<String> getBoje() {
        return boje;
    }

    public void setBoje(List<String> boje) {
        this.boje = boje;
    }

    public List<UslugaStampe> getUslugeStampe() {
        return uslugeStampe;
    }

    public void setUslugeStampe(List<UslugaStampe> uslugeStampe) {
        this.uslugeStampe = uslugeStampe;
    }

    
}