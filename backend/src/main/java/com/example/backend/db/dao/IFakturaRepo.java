package com.example.backend.db.dao;

import java.util.List;
import com.example.backend.models.Faktura;
import com.example.backend.models.StavkaFakture;

public interface IFakturaRepo {
    int kreirajFakturu(Faktura f);
    void dodajStavku(StavkaFakture s);
    List<Faktura> getPoKlijentu(int klijentId);
    List<Faktura> getPoStampariji(int stamparijaId);
    boolean promeniStatus(int fakturaId, String noviStatus);

    int getUkupanBrojFaktura();
    java.math.BigDecimal getUkupanPromet();
    java.util.Map<String, Integer> getBrojPoStatusu();

    Faktura getById(int id);

    int kreirajFakturaZaNabavku(int klijentId, int stamparijaId, java.math.BigDecimal ukupanIznos);
    void dodajStavkuNabavke(int fakturaId, String nazivProizvoda, int kolicina, java.math.BigDecimal cenaPoKomadu);
}