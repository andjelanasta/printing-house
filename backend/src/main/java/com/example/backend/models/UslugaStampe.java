package com.example.backend.models;

import java.math.BigDecimal;

public class UslugaStampe {

    private int id;
    private int proizvodId;
    private String tipStampe;
    private BigDecimal dodatnaCenaPoKomadu;
    private Integer maxSirinaMm;
    private Integer maxVisinaMm;

    public UslugaStampe() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProizvodId() {
        return proizvodId;
    }

    public void setProizvodId(int proizvodId) {
        this.proizvodId = proizvodId;
    }

    public String getTipStampe() {
        return tipStampe;
    }

    public void setTipStampe(String tipStampe) {
        this.tipStampe = tipStampe;
    }

    public BigDecimal getDodatnaCenaPoKomadu() {
        return dodatnaCenaPoKomadu;
    }

    public void setDodatnaCenaPoKomadu(BigDecimal dodatnaCenaPoKomadu) {
        this.dodatnaCenaPoKomadu = dodatnaCenaPoKomadu;
    }

    public Integer getMaxSirinaMm() {
        return maxSirinaMm;
    }

    public void setMaxSirinaMm(Integer maxSirinaMm) {
        this.maxSirinaMm = maxSirinaMm;
    }

    public Integer getMaxVisinaMm() {
        return maxVisinaMm;
    }

    public void setMaxVisinaMm(Integer maxVisinaMm) {
        this.maxVisinaMm = maxVisinaMm;
    }

    
}