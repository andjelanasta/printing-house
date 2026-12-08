import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { Faktura } from '../models/faktura';
import { Korisnik } from '../models/korisnik';
import { KorpaService, StavkaKorpe } from '../services/korpa-service';
import { FakturaService } from '../services/faktura-service';
import { JavnaNabavkaService } from '../services/javna-nabavka';
import { JavnaNabavka, StavkaNabavke } from '../models/javna-nabavka';

@Component({
  selector: 'app-korpa',
  imports: [],
  templateUrl: './korpa.html',
  styleUrl: './korpa.css',
})
export class Korpa {

  private korpaService = inject(KorpaService);
  private fakturaService = inject(FakturaService);
  private ruter = inject(Router);
  private javnaNabavkaService = inject(JavnaNabavkaService);

  stavke: StavkaKorpe[] = this.korpaService.getStavke();
  poruka = "";
  greska = false;

  ngOnInit() {
    this.stavke = this.korpaService.getStavke();
  }

  get ukupno(): number {
    return this.stavke.reduce((zbir, s) => zbir + s.ukupnaCenaStavke, 0);
  }

  obrisiStavku(index: number) {
    this.korpaService.obrisiStavku(index);
    this.stavke = this.korpaService.getStavke();
  }

  poruci() {
    const podaci = localStorage.getItem("user");
    if (!podaci) {
      this.poruka = "Morate biti prijavljeni.";
      this.greska = true;
      return;
    }
    const ulogovan: Korisnik = JSON.parse(podaci);

    if (this.stavke.length === 0) {
      this.poruka = "Korpa je prazna.";
      this.greska = true;
      return;
    }

    // Grupisemo stavke po stampariji - svaka stamparija dobija svoju posebnu fakturu
    const grupePoStampariji = new Map<number, StavkaKorpe[]>();
    for (const s of this.stavke) {
      if (!grupePoStampariji.has(s.stamparijaId)) {
        grupePoStampariji.set(s.stamparijaId, []);
      }
      grupePoStampariji.get(s.stamparijaId)!.push(s);
    }

    const zahtevi: Promise<any>[] = [];

    grupePoStampariji.forEach((stavkeGrupe, stamparijaId) => {
      const faktura: Faktura = {
        id: 0,
        klijentId: ulogovan.id,
        stamparijaId: stamparijaId,
        nazivStamparije: "",
        status: "NARUCENO",
        ukupanIznos: 0,
        datum: "",
        stavke: stavkeGrupe
      };

      const zahtev = new Promise((resolve, reject) => {
        this.fakturaService.poruci(faktura).subscribe({
          next: (data) => resolve(data),
          error: (err) => reject(err)
        });
      });
      zahtevi.push(zahtev);
    });

    Promise.all(zahtevi).then(() => {
      this.poruka = "Narudžbina je uspešno kreirana (" + grupePoStampariji.size + " faktura, po jedna za svaku štampariju).";
      this.greska = false;
      this.korpaService.isprazni();
      this.stavke = [];
      setTimeout(() => this.ruter.navigate(["/klijent"]), 3000);
    }).catch(() => {
      this.poruka = "Greška pri kreiranju jedne ili više narudžbina.";
      this.greska = true;
    });
  }




  get jePravnoLice(): boolean {
    const podaci = localStorage.getItem("user");
    if (!podaci) return false;
    const u = JSON.parse(podaci);
    return u.tipKorisnika === "KLIJENT_PRAVNO";
  }

  posaljiKaoJavnuNabavku() {
    const podaci = localStorage.getItem("user");
    if (!podaci) {
      this.poruka = "Morate biti prijavljeni.";
      this.greska = true;
      return;
    }
    const ulogovan = JSON.parse(podaci);

    if (this.stavke.length === 0) {
      this.poruka = "Korpa je prazna.";
      this.greska = true;
      return;
    }

    const stavkeNabavke: StavkaNabavke[] = this.stavke.map(s => ({
      id: 0,
      javnaNabavkaId: 0,
      nazivProizvoda: s.nazivProizvoda,
      kolicina: s.kolicina
    }));

    const nabavka: JavnaNabavka = {
      id: 0,
      klijentId: ulogovan.id,
      nazivKlijenta: "",
      datumOtvaranja: "",
      datumZatvaranja: "",
      status: "OTVORENA",
      stamparijaPobednikId: null,
      nazivPobednika: "",
      fakturaId: null,
      stavke: stavkeNabavke
    };

    this.javnaNabavkaService.kreiraj(nabavka).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.korpaService.isprazni();
        this.stavke = [];
        setTimeout(() => this.ruter.navigate(["/moje-nabavke"]), 3000);
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri otvaranju nabavke.";
        this.greska = true;
      }
    });
  }
}