import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Faktura } from '../models/faktura';
import { Korisnik } from '../models/korisnik';
import { FakturaService } from '../services/faktura-service';
import { KorisnikService } from '../services/korisnik-service';

@Component({
  selector: 'app-klijent',
  imports: [FormsModule],
  templateUrl: './klijent.html',
  styleUrl: './klijent.css',
})
export class Klijent implements OnInit {

  private fakturaService = inject(FakturaService);
  private korisnikService = inject(KorisnikService);

  ulogovan: Korisnik | null = null;
  fakture: Faktura[] = [];

  // forma za izmenu profila
  editIme = "";
  editPrezime = "";
  editTelefon = "";
  editEmail = "";
  editNazivInstitucije = "";
  editAdresa = "";
  slikaFajl: File | null = null;

  editMod = false;
  poruka = "";
  greska = false;

  ngOnInit() {
    const podaci = localStorage.getItem("user");
    this.ulogovan = podaci ? JSON.parse(podaci) : null;

    if (!this.ulogovan) return;

    this.popuniFormu();
    this.fakturaService.getPoKlijentu(this.ulogovan.id).subscribe(data => this.fakture = data);
  }

  popuniFormu() {
    if (!this.ulogovan) return;
    this.editIme = this.ulogovan.ime;
    this.editPrezime = this.ulogovan.prezime;
    this.editTelefon = this.ulogovan.telefon;
    this.editEmail = this.ulogovan.email;
    this.editNazivInstitucije = this.ulogovan.nazivInstitucije;
    this.editAdresa = this.ulogovan.adresa;
  }

  ukljuciEditMod() {
    this.editMod = true;
    this.popuniFormu();
  }

  otkaziIzmenu() {
    this.editMod = false;
    this.poruka = "";
  }

  sacuvajIzmenu() {
    if (!this.ulogovan) return;

    const podaciZaSlanje: Korisnik = {
      ...this.ulogovan,
      ime: this.editIme,
      prezime: this.editPrezime,
      telefon: this.editTelefon,
      email: this.editEmail,
      nazivInstitucije: this.editNazivInstitucije,
      adresa: this.editAdresa
    };

    this.korisnikService.izmeniProfil(this.ulogovan.id, podaciZaSlanje).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.editMod = false;

        // azuriramo localStorage i lokalni prikaz odmah, da ne moramo ponovo da logujemo korisnika
        if (this.ulogovan) {
          this.ulogovan.ime = this.editIme;
          this.ulogovan.prezime = this.editPrezime;
          this.ulogovan.telefon = this.editTelefon;
          this.ulogovan.email = this.editEmail;
          this.ulogovan.nazivInstitucije = this.editNazivInstitucije;
          this.ulogovan.adresa = this.editAdresa;
          localStorage.setItem("user", JSON.stringify(this.ulogovan));
        }
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri izmeni.";
        this.greska = true;
      }
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.slikaFajl = input.files[0];
    }
  }

  promeniSliku() {
    if (!this.ulogovan || !this.slikaFajl) return;

    const formData = new FormData();
    formData.append("slika", this.slikaFajl);

    this.korisnikService.izmeniProfilnuSliku(this.ulogovan.id, formData).subscribe({
      next: () => {
        this.korisnikService.getById(this.ulogovan!.id).subscribe(data => {
          this.ulogovan = data;
          localStorage.setItem("user", JSON.stringify(data));
          this.slikaFajl = null;
          this.poruka = "Profilna slika je uspešno izmenjena.";
          this.greska = false;
        });
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri promeni slike.";
        this.greska = true;
      }
    });
  }
}