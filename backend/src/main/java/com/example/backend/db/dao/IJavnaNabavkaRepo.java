package com.example.backend.db.dao;

import java.util.List;
import com.example.backend.models.JavnaNabavka;

public interface IJavnaNabavkaRepo {
    int kreiraj(JavnaNabavka nabavka);
    void dodajStavku(int nabavkaId, String nazivProizvoda, int kolicina);
    List<JavnaNabavka> getPoKlijentu(int klijentId);
    JavnaNabavka getById(int id);
    List<JavnaNabavka> getOtvorene();

    List<Integer> getIstekleOtvorene(); // vraca ID-jeve nabavki kojima je prosao rok, a jos su OTVORENE
    boolean zatvoriNabavku(int nabavkaId, Integer stamparijaPobednikId, Integer fakturaId);
}