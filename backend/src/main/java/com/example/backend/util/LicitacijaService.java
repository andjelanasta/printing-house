package com.example.backend.util;

import java.math.BigDecimal;
import java.util.List;

import com.example.backend.db.dao.FakturaRepo;
import com.example.backend.db.dao.JavnaNabavkaRepo;
import com.example.backend.db.dao.PonudaRepo;
import com.example.backend.models.JavnaNabavka;
import com.example.backend.models.Ponuda;
import com.example.backend.models.StavkaNabavke;
import com.example.backend.models.StavkaPonude;

public class LicitacijaService {

    private static final JavnaNabavkaRepo nabavkaRepo = new JavnaNabavkaRepo();
    private static final PonudaRepo ponudaRepo = new PonudaRepo();
    private static final FakturaRepo fakturaRepo = new FakturaRepo();

    public static void obradiIstekleNabavke() {
        List<Integer> istekle = nabavkaRepo.getIstekleOtvorene();

        for (Integer nabavkaId : istekle) {
            JavnaNabavka nabavka = nabavkaRepo.getById(nabavkaId);
            if (nabavka == null) continue;

            List<Ponuda> ponude = ponudaRepo.getPoNabavci(nabavkaId);

            if (ponude.isEmpty()) {
                nabavkaRepo.zatvoriNabavku(nabavkaId, null, null);
                continue;
            }

            Ponuda pobednicka = ponude.get(0); // najjeftinija (SQL vec sortira ASC)

            int fakturaId = fakturaRepo.kreirajFakturaZaNabavku(
                nabavka.getKlijentId(), pobednicka.getStamparijaId(), pobednicka.getUkupnaCena()
            );

            for (StavkaNabavke stavkaNabavke : nabavka.getStavke()) {
                BigDecimal cenaPoKomadu = pronadjiCenuIzPonude(pobednicka.getId(), stavkaNabavke.getId());
                fakturaRepo.dodajStavkuNabavke(fakturaId, stavkaNabavke.getNazivProizvoda(),
                        stavkaNabavke.getKolicina(), cenaPoKomadu);
            }

            nabavkaRepo.zatvoriNabavku(nabavkaId, pobednicka.getStamparijaId(), fakturaId);
        }
    }

    private static BigDecimal pronadjiCenuIzPonude(int ponudaId, int stavkaNabavkeId) {
        // pojednostavljeno - direktan upit umesto ucitavanja cele liste stavki ponude
        return com.example.backend.db.dao.PonudaRepo.getCenaZaStavku(ponudaId, stavkaNabavkeId);
    }
}