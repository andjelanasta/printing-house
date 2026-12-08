package com.example.backend.db.dao;

import java.util.List;

import com.example.backend.models.Korisnik;

public interface IKorisnikRepo {

    int brojStamparija();

    Korisnik getByKorisnickoIme(String korisnickoIme);

    Korisnik login(String korisnickoIme, String lozinka);
    boolean existsByKorisnickoIme(String korisnickoIme);
    boolean existsByEmail(String email);
    boolean registrujKlijentaFizickoLice(Korisnik k);

    boolean registrujPravnoLiceIliStampara(Korisnik k);
    List<Korisnik> getTopStamparije(int limit);

    boolean existsByMaticniBroj(String maticniBroj);
    boolean existsByPib(String pib);

    List<Korisnik> getNaCekanju();
    List<Korisnik> getSveOsimAdmina();
    boolean promeniStatus(int korisnikId, String noviStatus);
    boolean obrisiKorisnika(int korisnikId);
    int getBrojPoTipu(String tip);
    int getUkupanBrojKorisnika();

    Korisnik getByEmail(String email);
    boolean promeniLozinku(int korisnikId, String novaLozinkaHash);

    boolean izmeniProfil(Korisnik k);
    boolean izmeniProfilnuSliku(int korisnikId, String imeSlike);

    Korisnik getById(int id);
    
}
