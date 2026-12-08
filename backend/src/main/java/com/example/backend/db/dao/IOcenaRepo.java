package com.example.backend.db.dao;

public interface IOcenaRepo {
    String getOcenaKlijenta(int proizvodId, int klijentId); // vraca "LIKE", "DISLIKE" ili null
    void postaviOcenu(int proizvodId, int klijentId, String tip);
    void obrisiOcenu(int proizvodId, int klijentId);
}