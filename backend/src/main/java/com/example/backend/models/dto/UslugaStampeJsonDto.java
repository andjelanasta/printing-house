package com.example.backend.models.dto;

import java.math.BigDecimal;

public class UslugaStampeJsonDto {
    private String idUsluge;
    private String tipStampe;
    private BigDecimal dodatnaCenaPoKomadu;
    private Integer maxSirinaMm;
    private Integer maxVisinaMm;
    public String getIdUsluge() {
        return idUsluge;
    }
    public void setIdUsluge(String idUsluge) {
        this.idUsluge = idUsluge;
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