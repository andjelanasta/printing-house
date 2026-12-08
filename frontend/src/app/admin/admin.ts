import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Kategorija } from '../models/kategorija';
import { Potkategorija } from '../models/potkategorija';
import { Korisnik } from '../models/korisnik';
import { Statistika } from '../models/statistika';
import { KategorijaService } from '../services/kategorija-service';
import { PotkategorijaService } from '../services/potkategorija-service';
import { KorisnikService } from '../services/korisnik-service';
import { StatistikaService } from '../services/statistika-service';

@Component({
  selector: 'app-admin',
  imports: [FormsModule],
  templateUrl: './admin.html',
  styleUrl: './admin.css',
})
export class Admin implements OnInit {

  private kategorijaService = inject(KategorijaService);
  private potkategorijaService = inject(PotkategorijaService);
  private korisnikService = inject(KorisnikService);
  private statistikaService = inject(StatistikaService);

  kategorije: Kategorija[] = [];
  potkategorije: Potkategorija[] = [];

  novaKategorija = "";
  izmenaKategorijeId: number | null = null;
  izmenaKategorijeNaziv = "";

  novaPotkategorijaNaziv = "";
  novaPotkategorijaKategorijaId = 0;

  // novo za Dan 9:
  korisniciNaCekanju: Korisnik[] = [];
  sviKorisnici: Korisnik[] = [];
  statistika: Statistika | null = null;
  narudzbinePoStatusu: { [status: string]: number } = {};

  aktivniTab: "kategorije" | "korisnici" | "statistika" = "kategorije";

  poruka = "";
  greska = false;

  ngOnInit() {
    this.ucitaj();
    this.ucitajKorisnike();
    this.ucitajStatistiku();
  }

  ucitaj() {
    this.kategorijaService.getSve().subscribe(data => this.kategorije = data);
    this.potkategorijaService.getSve().subscribe(data => this.potkategorije = data);
  }

  ucitajKorisnike() {
    this.korisnikService.getNaCekanju().subscribe(data => this.korisniciNaCekanju = data);
    this.korisnikService.getSve().subscribe(data => this.sviKorisnici = data);
  }

  ucitajStatistiku() {
    this.statistikaService.getOpsta().subscribe(data => this.statistika = data);
    this.statistikaService.getNarudzbinePoStatusu().subscribe(data => this.narudzbinePoStatusu = data);
  }

  odobri(korisnikId: number) {
    this.korisnikService.promeniStatus(korisnikId, "ODOBREN").subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ucitajKorisnike();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  odbij(korisnikId: number) {
    if (!confirm("Odbiti registraciju ovog korisnika?")) return;
    this.korisnikService.promeniStatus(korisnikId, "ODBIJEN").subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ucitajKorisnike();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  blokiraj(korisnikId: number) {
    this.korisnikService.promeniStatus(korisnikId, "ODBIJEN").subscribe({
      next: () => this.ucitajKorisnike(),
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  odblokiraj(korisnikId: number) {
    this.korisnikService.promeniStatus(korisnikId, "ODOBREN").subscribe({
      next: () => this.ucitajKorisnike(),
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  obrisiKorisnika(korisnikId: number) {
    if (!confirm("Trajno obrisati korisnika? Ovo briše i sve njegove proizvode/narudžbine.")) return;
    this.korisnikService.obrisi(korisnikId).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ucitajKorisnike();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri brisanju (proveri da li ima povezanih narudžbina/proizvoda).";
        this.greska = true;
      }
    });
  }

  // --- postojece metode za kategorije/potkategorije ostaju iste ---

  dodajKategoriju() {
    if (!this.novaKategorija.trim()) return;
    this.kategorijaService.dodaj({ id: 0, naziv: this.novaKategorija }).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.novaKategorija = "";
        this.ucitaj();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  pocniIzmenuKategorije(k: Kategorija) {
    this.izmenaKategorijeId = k.id;
    this.izmenaKategorijeNaziv = k.naziv;
  }

  sacuvajIzmenuKategorije() {
    if (this.izmenaKategorijeId === null) return;
    this.kategorijaService.izmeni(this.izmenaKategorijeId, { id: this.izmenaKategorijeId, naziv: this.izmenaKategorijeNaziv }).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.izmenaKategorijeId = null;
        this.ucitaj();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  obrisiKategoriju(id: number) {
    if (!confirm("Obrisati kategoriju? Ovo je nepovratno.")) return;
    this.kategorijaService.obrisi(id).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ucitaj();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri brisanju.";
        this.greska = true;
      }
    });
  }

  dodajPotkategoriju() {
    if (!this.novaPotkategorijaNaziv.trim() || !this.novaPotkategorijaKategorijaId) {
      this.poruka = "Izaberite kategoriju i unesite naziv potkategorije.";
      this.greska = true;
      return;
    }
    this.potkategorijaService.dodaj({
      id: 0,
      naziv: this.novaPotkategorijaNaziv,
      kategorijaId: this.novaPotkategorijaKategorijaId,
      nazivKategorije: ""
    }).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.novaPotkategorijaNaziv = "";
        this.ucitaj();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }

  obrisiPotkategoriju(id: number) {
    if (!confirm("Obrisati potkategoriju?")) return;
    this.potkategorijaService.obrisi(id).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ucitaj();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri brisanju.";
        this.greska = true;
      }
    });
  }

  // helper za template - Object.keys ne moze direktno u Angular template-u
  get statusiPromet() {
    return Object.entries(this.narudzbinePoStatusu);
  }
}