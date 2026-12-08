package com.example.backend.models.dto;

import java.math.BigDecimal;

public class StavkaPonudeDto {
    private int stavkaNabavkeId;
    private int kolicina;
    private BigDecimal cenaPoKomadu;

    public int getStavkaNabavkeId() { return stavkaNabavkeId; }
    public void setStavkaNabavkeId(int stavkaNabavkeId) { this.stavkaNabavkeId = stavkaNabavkeId; }
    public int getKolicina() { return kolicina; }
    public void setKolicina(int kolicina) { this.kolicina = kolicina; }
    public BigDecimal getCenaPoKomadu() { return cenaPoKomadu; }
    public void setCenaPoKomadu(BigDecimal cenaPoKomadu) { this.cenaPoKomadu = cenaPoKomadu; }
}