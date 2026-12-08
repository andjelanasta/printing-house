package com.example.backend.db.dao;

import java.util.List;
import com.example.backend.models.Komentar;

public interface IKomentarRepo {
    List<Komentar> getPoProizvodu(int proizvodId);
    boolean dodaj(Komentar k);
    boolean obrisi(int id);
}