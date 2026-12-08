import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { KorisnikService } from '../services/korisnik-service';


@Component({
  selector: 'app-admin-login',
  imports: [FormsModule],
  templateUrl: './admin-login.html',
  styleUrl: './admin-login.css',
})
export class AdminLogin {

  private korisnikService = inject(KorisnikService);
  private ruter = inject(Router);

  korisnickoIme = "";
  lozinka = "";
  poruka = "";

  login() {
    this.korisnikService.login(this.korisnickoIme, this.lozinka).subscribe({
      next: (data) => {
        if (data.tipKorisnika !== "ADMIN") {
          this.poruka = "Ovaj nalog nije administratorski.";
          return;
        }
        localStorage.setItem("user", JSON.stringify(data));
        this.ruter.navigate(["/admin"]);
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri prijavi.";
      }
    });
  }
}