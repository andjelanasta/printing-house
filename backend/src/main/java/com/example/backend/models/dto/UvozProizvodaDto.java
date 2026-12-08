package com.example.backend.models.dto;

import java.util.List;

public class UvozProizvodaDto {
    private String stampaorijaId;
    private String nazivStamparije;
    private List<ProizvodJsonDto> proizvodi;
    public String getStampaorijaId() {
        return stampaorijaId;
    }
    public void setStampaorijaId(String stampaorijaId) {
        this.stampaorijaId = stampaorijaId;
    }
    public String getNazivStamparije() {
        return nazivStamparije;
    }
    public void setNazivStamparije(String nazivStamparije) {
        this.nazivStamparije = nazivStamparije;
    }
    public List<ProizvodJsonDto> getProizvodi() {
        return proizvodi;
    }
    public void setProizvodi(List<ProizvodJsonDto> proizvodi) {
        this.proizvodi = proizvodi;
    }

    
}