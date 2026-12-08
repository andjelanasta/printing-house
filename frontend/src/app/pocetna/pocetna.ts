import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { KorisnikService } from '../services/korisnik-service';
import { Korisnik } from '../models/korisnik';
import { ProizvodService } from '../services/proizvod-service';
import { Proizvod } from '../models/proizvod';

@Component({
  selector: 'app-pocetna',
  imports: [FormsModule, RouterLink],
  templateUrl: './pocetna.html',
  styleUrl: './pocetna.css',
})
export class Pocetna {
  private korisnikService = inject(KorisnikService);
  private ruter = inject(Router);

  private proizvodService = inject(ProizvodService);
  topProizvodi: Proizvod[] = [];

  korisnickoIme = "";
  lozinka = "";
  poruka = "";

  topStamparije: Korisnik[] = [];

  ngOnInit() {
    this.korisnikService.topStamparije().subscribe({
      next: (data) => this.topStamparije = data,
      error: (err) => console.error(err)
    });
    this.proizvodService.top(5).subscribe({
      next: (data) => this.topProizvodi = data,
      error: (err) => console.error(err)
    });
  }

  login() {
    this.korisnikService.login(this.korisnickoIme, this.lozinka).subscribe({
      next: (data) => {
        if (data.tipKorisnika === "ADMIN") {
          this.poruka = "Prijava nije moguća preko javne forme.";
          return;
        }

        this.poruka = "";
        localStorage.setItem("user", JSON.stringify(data));

        if (data.tipKorisnika === "KLIJENT_FIZICKO" || data.tipKorisnika === "KLIJENT_PRAVNO") {
          this.ruter.navigate(["/klijent"]);
        } else if (data.tipKorisnika === "STAMPAR") {
          this.ruter.navigate(["/stampar"]);
        }
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri prijavi.";
      }
    });
  }

  

}
