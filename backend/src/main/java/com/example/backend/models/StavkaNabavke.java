package com.example.backend.models;

public class StavkaNabavke {

    private int id;
    private int javnaNabavkaId;
    private String nazivProizvoda;
    private int kolicina;

    public StavkaNabavke() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getJavnaNabavkaId() {
        return javnaNabavkaId;
    }

    public void setJavnaNabavkaId(int javnaNabavkaId) {
        this.javnaNabavkaId = javnaNabavkaId;
    }

    public String getNazivProizvoda() {
        return nazivProizvoda;
    }

    public void setNazivProizvoda(String nazivProizvoda) {
        this.nazivProizvoda = nazivProizvoda;
    }

    public int getKolicina() {
        return kolicina;
    }

    public void setKolicina(int kolicina) {
        this.kolicina = kolicina;
    }

    
}