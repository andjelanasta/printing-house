package com.example.backend.db.dao;

import java.math.BigDecimal;
import java.util.List;
import com.example.backend.models.Ponuda;

public interface IPonudaRepo {
    boolean vecPoslataPonuda(int nabavkaId, int stamparijaId);
    int posaljiPonudu(int nabavkaId, int stamparijaId, BigDecimal ukupnaCena);
    void dodajStavkuPonude(int ponudaId, int stavkaNabavkeId, BigDecimal cenaPoKomadu);
    List<Ponuda> getPoNabavci(int nabavkaId);
    BigDecimal getMojaPonuda(int nabavkaId, int stamparijaId);
}