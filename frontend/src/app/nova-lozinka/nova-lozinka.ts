import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { KorisnikService } from '../services/korisnik-service';


@Component({
  selector: 'app-nova-lozinka',
  imports: [FormsModule],
  templateUrl: './nova-lozinka.html',
  styleUrl: './nova-lozinka.css',
})
export class NovaLozinka implements OnInit {

  private korisnikService = inject(KorisnikService);
  private ruta = inject(ActivatedRoute);
  private ruter = inject(Router);

  token = "";
  novaLozinka = "";
  poruka = "";
  greska = false;

  private passwordRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*(),.?":{}|<>])[A-Za-z][A-Za-z\d!@#$%^&*(),.?":{}|<>]{7,11}$/;

  ngOnInit() {
    this.token = this.ruta.snapshot.queryParamMap.get("token") || "";
    if (!this.token) {
      this.poruka = "Nevalidan link.";
      this.greska = true;
    }
  }

  resetuj() {
    if (!this.passwordRegex.test(this.novaLozinka)) {
      this.poruka = "Lozinka mora imati 8-12 karaktera, početi slovom, sadržati veliko slovo, broj i specijalni karakter.";
      this.greska = true;
      return;
    }

    this.korisnikService.resetujLozinku(this.token, this.novaLozinka).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        setTimeout(() => this.ruter.navigate(["/"]), 2500);
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška.";
        this.greska = true;
      }
    });
  }
}