package com.example.backend.models;

import java.math.BigDecimal;

public class StavkaPonude {

    private int id;
    private int ponudaId;
    private int stavkaNabavkeId;
    private BigDecimal cenaPoKomadu;

    public StavkaPonude() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPonudaId() { return ponudaId; }
    public void setPonudaId(int ponudaId) { this.ponudaId = ponudaId; }
    public int getStavkaNabavkeId() { return stavkaNabavkeId; }
    public void setStavkaNabavkeId(int stavkaNabavkeId) { this.stavkaNabavkeId = stavkaNabavkeId; }
    public BigDecimal getCenaPoKomadu() { return cenaPoKomadu; }
    public void setCenaPoKomadu(BigDecimal cenaPoKomadu) { this.cenaPoKomadu = cenaPoKomadu; }
}