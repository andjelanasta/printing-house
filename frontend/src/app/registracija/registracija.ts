import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { KorisnikService } from '../services/korisnik-service';

@Component({
  selector: 'app-registracija',
  imports: [FormsModule, RouterLink],
  templateUrl: './registracija.html',
  styleUrl: './registracija.css',
})
export class Registracija {

  
    private korisnikService = inject(KorisnikService);
    private ruter = inject(Router);

    tipRegistracije = "KLIJENT_FIZICKO"; // KLIJENT_FIZICKO, KLIJENT_PRAVNO, STAMPAR

    korisnickoIme = "";
    lozinka = "";
    ime = "";
    prezime = "";
    telefon = "";
    email = "";
    slikaFajl: File | null = null;

    // samo za pravno lice / stampara
    nazivInstitucije = "";
    adresa = "";
    maticniBroj = "";
    pib = "";

    poruka = "";
    greska = false;

    private passwordRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*(),.?":{}|<>])[A-Za-z][A-Za-z\d!@#$%^&*(),.?":{}|<>]{7,11}$/;

    onFileSelected(event: Event) {
      const input = event.target as HTMLInputElement;
      if (input.files && input.files.length > 0) {
        this.slikaFajl = input.files[0];
      }
    }

    get jePravnoLiceIliStampar(): boolean {
      return this.tipRegistracije !== "KLIJENT_FIZICKO";
    }

    registruj() {
      this.poruka = "";
      this.greska = false;

      if (!this.passwordRegex.test(this.lozinka)) {
        this.poruka = "Lozinka mora imati 8-12 karaktera, početi slovom, sadržati veliko slovo, broj i specijalni karakter.";
        this.greska = true;
        return;
      }
      if (!this.korisnickoIme || !this.ime || !this.prezime || !this.email) {
        this.poruka = "Popunite sva obavezna polja.";
        this.greska = true;
        return;
      }

      if (this.jePravnoLiceIliStampar) {
        if (!this.nazivInstitucije || !this.adresa) {
          this.poruka = "Popunite naziv institucije i adresu.";
          this.greska = true;
          return;
        }
        if (!/^\d{8}$/.test(this.maticniBroj)) {
          this.poruka = "Matični broj mora imati tačno 8 cifara.";
          this.greska = true;
          return;
        }
        if (!/^\d{9}$/.test(this.pib)) {
          this.poruka = "PIB mora imati tačno 9 cifara.";
          this.greska = true;
          return;
        }
      }

      const formData = new FormData();
      formData.append("korisnickoIme", this.korisnickoIme);
      formData.append("lozinka", this.lozinka);
      formData.append("ime", this.ime);
      formData.append("prezime", this.prezime);
      formData.append("telefon", this.telefon);
      formData.append("email", this.email);
      if (this.slikaFajl) {
        formData.append("profilnaSlika", this.slikaFajl);
      }

      if (this.tipRegistracije === "KLIJENT_FIZICKO") {
        this.korisnikService.registracijaFizicko(formData).subscribe({
          next: (data) => this.uspesnaRegistracija(data.message),
          error: (err) => this.neuspesnaRegistracija(err)
        });
      } else {
        formData.append("tipKorisnika", this.tipRegistracije);
        formData.append("nazivInstitucije", this.nazivInstitucije);
        formData.append("adresa", this.adresa);
        formData.append("maticniBroj", this.maticniBroj);
        formData.append("pib", this.pib);

        this.korisnikService.registracijaPravnoLice(formData).subscribe({
          next: (data) => this.uspesnaRegistracija(data.message),
          error: (err) => this.neuspesnaRegistracija(err)
        });
      }
    }

    private uspesnaRegistracija(poruka: string) {
      this.poruka = poruka;
      this.greska = false;
      setTimeout(() => this.ruter.navigate(["/"]), 2500);
    }

    private neuspesnaRegistracija(err: any) {
      this.poruka = err.error?.message || "Greška pri registraciji.";
      this.greska = true;
    }


}
