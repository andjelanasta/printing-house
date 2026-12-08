package com.example.backend.db.dao;

import java.util.List;
import com.example.backend.models.Kategorija;

public interface IKategorijaRepo {
    List<Kategorija> getSve();
    boolean postoji(String naziv);
    boolean dodaj(Kategorija k);
    boolean izmeni(Kategorija k);
    boolean obrisi(int id);
}