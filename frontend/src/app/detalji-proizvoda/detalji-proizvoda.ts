import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { Proizvod } from '../models/proizvod';
import { Komentar } from '../models/komentar';
import { Korisnik } from '../models/korisnik';
import { ProizvodService } from '../services/proizvod-service';
import { KorpaService, StavkaKorpe } from '../services/korpa-service';
import { OcenaService } from '../services/ocena-service';
import { KomentarService } from '../services/komentar-service';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-detalji-proizvoda',
  imports: [FormsModule, DatePipe],
  templateUrl: './detalji-proizvoda.html',
  styleUrl: './detalji-proizvoda.css',
})
export class DetaljiProizvoda implements OnInit {

  private proizvodService = inject(ProizvodService);
  private korpaService = inject(KorpaService);
  private ocenaService = inject(OcenaService);
  private komentarService = inject(KomentarService);
  private ruta = inject(ActivatedRoute);
  private ruter = inject(Router);

  proizvod: Proizvod | null = null;
  greska = "";

  izabranaBoja = "";
  izabranaUslugaId: number | null = null;
  kolicina = 1;
  tekstZaStampu = "";
  poruka = "";

  ulogovan: Korisnik | null = null;

  brojLajkova = 0;
  brojDislajkova = 0;
  mojaOcena: string | null = null;

  komentari: Komentar[] = [];
  noviKomentar = "";

  ngOnInit() {
    const podaci = localStorage.getItem("user");
    this.ulogovan = podaci ? JSON.parse(podaci) : null;

    const id = Number(this.ruta.snapshot.paramMap.get("id"));
    this.proizvodService.detalji(id).subscribe({
      next: (data) => {
        this.proizvod = data;
        if (data.boje.length > 0) this.izabranaBoja = data.boje[0];
        this.ucitajOcene(id);
        this.ucitajKomentare(id);
      },
      error: () => this.greska = "Proizvod nije pronađen."
    });
  }

  ucitajOcene(proizvodId: number) {
    this.ocenaService.getBrojOcena(proizvodId).subscribe(data => {
      this.brojLajkova = data[0];
      this.brojDislajkova = data[1];
    });
    if (this.ulogovan) {
      this.ocenaService.getMojaOcena(proizvodId, this.ulogovan.id).subscribe(data => this.mojaOcena = data);
    }
  }

  ucitajKomentare(proizvodId: number) {
    this.komentarService.getPoProizvodu(proizvodId).subscribe(data => this.komentari = data);
  }

  oceni(tip: string) {
    if (!this.ulogovan || !this.proizvod) return;
    this.ocenaService.postaviOcenu(this.proizvod.id, this.ulogovan.id, tip).subscribe(() => {
      this.ucitajOcene(this.proizvod!.id);
    });
  }

  posaljiKomentar() {
    if (!this.ulogovan || !this.proizvod || !this.noviKomentar.trim()) return;

    const k: Komentar = {
      id: 0,
      proizvodId: this.proizvod.id,
      klijentId: this.ulogovan.id,
      imeKlijenta: "",
      tekst: this.noviKomentar,
      datum: ""
    };

    this.komentarService.dodaj(k).subscribe(() => {
      this.noviKomentar = "";
      this.ucitajKomentare(this.proizvod!.id);
    });
  }

  get ukupnaCena(): number {
    if (!this.proizvod) return 0;
    const usluga = this.proizvod.uslugeStampe.find(u => u.id === this.izabranaUslugaId);
    const cenaPoKomadu = this.proizvod.jedinicnaCena + (usluga ? usluga.dodatnaCenaPoKomadu : 0);
    return cenaPoKomadu * this.kolicina;
  }

  dodajUKorpu() {
    if (!this.proizvod) return;
    if (!this.ulogovan) {
      this.poruka = "Morate biti prijavljeni da biste dodali proizvod u korpu.";
      return;
    }

    const usluga = this.proizvod.uslugeStampe.find(u => u.id === this.izabranaUslugaId);
    const cenaPoKomadu = this.proizvod.jedinicnaCena + (usluga ? usluga.dodatnaCenaPoKomadu : 0);

    const stavka: StavkaKorpe = {
      id: 0, fakturaId: 0, proizvodId: this.proizvod.id, nazivProizvoda: this.proizvod.naziv,
      kolicina: this.kolicina, boja: this.izabranaBoja, uslugaStampeId: this.izabranaUslugaId,
      nazivUsluge: usluga ? usluga.tipStampe : "", tekstZaStampu: this.tekstZaStampu,
      slikaZaStampu: "", cenaPoKomadu: cenaPoKomadu, ukupnaCenaStavke: cenaPoKomadu * this.kolicina,
      stamparijaId: this.proizvod.stamparijaId, slikaProizvoda: this.proizvod.slikaUrl
    };

    this.korpaService.dodajStavku(stavka);
    this.poruka = "Proizvod je dodat u korpu.";
  }

  idiNaKorpu() {
    this.ruter.navigate(["/korpa"]);
  }
}