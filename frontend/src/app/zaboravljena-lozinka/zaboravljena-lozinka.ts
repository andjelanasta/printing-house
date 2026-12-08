import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { KorisnikService } from '../services/korisnik-service';

@Component({
  selector: 'app-zaboravljena-lozinka',
  imports: [FormsModule, RouterLink],
  templateUrl: './zaboravljena-lozinka.html',
  styleUrl: './zaboravljena-lozinka.css',
})
export class ZaboravljenaLozinka {

  private korisnikService = inject(KorisnikService);

  email = "";
  poruka = "";
  poslato = false;

  posalji() {
    if (!this.email) return;
    this.korisnikService.zatraziResetLozinke(this.email).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.poslato = true;
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
      }
    });
  }
}