package com.example.backend.models;

import java.math.BigDecimal;
import java.util.List;

public class Ponuda {

    private int id;
    private int javnaNabavkaId;
    private int stamparijaId;
    private BigDecimal ukupnaCena;
    private List<StavkaPonude> stavke;

    public Ponuda() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getJavnaNabavkaId() { return javnaNabavkaId; }
    public void setJavnaNabavkaId(int javnaNabavkaId) { this.javnaNabavkaId = javnaNabavkaId; }
    public int getStamparijaId() { return stamparijaId; }
    public void setStamparijaId(int stamparijaId) { this.stamparijaId = stamparijaId; }
    public BigDecimal getUkupnaCena() { return ukupnaCena; }
    public void setUkupnaCena(BigDecimal ukupnaCena) { this.ukupnaCena = ukupnaCena; }
    public List<StavkaPonude> getStavke() { return stavke; }
    public void setStavke(List<StavkaPonude> stavke) { this.stavke = stavke; }
}