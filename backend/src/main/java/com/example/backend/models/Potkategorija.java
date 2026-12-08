package com.example.backend.models;

public class Potkategorija {

    private int id;
    private String naziv;
    private int kategorijaId;
    private String nazivKategorije; // popunjava se samo pri citanju (JOIN), radi lakseg prikaza na frontendu

    public Potkategorija() {}

    public Potkategorija(int id, String naziv, int kategorijaId) {
        this.id = id;
        this.naziv = naziv;
        this.kategorijaId = kategorijaId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public int getKategorijaId() {
        return kategorijaId;
    }

    public void setKategorijaId(int kategorijaId) {
        this.kategorijaId = kategorijaId;
    }

    public String getNazivKategorije() {
        return nazivKategorije;
    }

    public void setNazivKategorije(String nazivKategorije) {
        this.nazivKategorije = nazivKategorije;
    }

    
}