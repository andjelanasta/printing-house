package com.example.backend.models.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProizvodJsonDto {
    private String sifra;
    private String naziv;
    private String opis;
    private String kategorija;
    private String potkategorija;
    private BigDecimal jedinicnaCena;
    private int kolicinaNaLageru;
    private List<String> dostupneBoje;
    private String slikaUrl;
    private List<String> dodatneSlike;
    private List<UslugaStampeJsonDto> uslugeStampe;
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
    public String getKategorija() {
        return kategorija;
    }
    public void setKategorija(String kategorija) {
        this.kategorija = kategorija;
    }
    public String getPotkategorija() {
        return potkategorija;
    }
    public void setPotkategorija(String potkategorija) {
        this.potkategorija = potkategorija;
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
    public List<String> getDostupneBoje() {
        return dostupneBoje;
    }
    public void setDostupneBoje(List<String> dostupneBoje) {
        this.dostupneBoje = dostupneBoje;
    }
    public String getSlikaUrl() {
        return slikaUrl;
    }
    public void setSlikaUrl(String slikaUrl) {
        this.slikaUrl = slikaUrl;
    }
    public List<String> getDodatneSlike() {
        return dodatneSlike;
    }
    public void setDodatneSlike(List<String> dodatneSlike) {
        this.dodatneSlike = dodatneSlike;
    }
    public List<UslugaStampeJsonDto> getUslugeStampe() {
        return uslugeStampe;
    }
    public void setUslugeStampe(List<UslugaStampeJsonDto> uslugeStampe) {
        this.uslugeStampe = uslugeStampe;
    }

    
}