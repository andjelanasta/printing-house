package com.example.backend.db.dao;

import java.util.List;
import com.example.backend.models.Proizvod;

public interface IProizvodRepo {
    List<Proizvod> getPoStampariji(int stamparijaId);
    Proizvod getById(int id);
    int dodaj(Proizvod p); // vraca id novog proizvoda (0 ako neuspesno)
    void dodajBoju(int proizvodId, String boja);
    void dodajUslugu(int proizvodId, String tipStampe, java.math.BigDecimal cena, Integer maxSirina, Integer maxVisina);
    boolean obrisi(int id);

    List<Proizvod> pretraga(String tekst, Integer kategorijaId, Integer potkategorijaId, java.math.BigDecimal cenaOd, java.math.BigDecimal cenaDo, String sortiranje);
    List<Proizvod> getTop(int limit);

    int getBrojLajkova(int proizvodId);
    int getBrojDislajkova(int proizvodId);

    int getUkupanBrojProizvoda();

    boolean izmeni(Proizvod p);
    void obrisiSveBoje(int proizvodId);
}