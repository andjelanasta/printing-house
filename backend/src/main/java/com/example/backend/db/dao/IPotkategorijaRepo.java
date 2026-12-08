package com.example.backend.db.dao;

import java.util.List;
import com.example.backend.models.Potkategorija;

public interface IPotkategorijaRepo {
    List<Potkategorija> getSve();
    List<Potkategorija> getPoKategoriji(int kategorijaId);
    boolean postoji(String naziv, int kategorijaId);
    boolean dodaj(Potkategorija p);
    boolean izmeni(Potkategorija p);
    boolean obrisi(int id);
}