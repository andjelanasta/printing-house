import { Component, inject } from '@angular/core';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { Korisnik } from '../models/korisnik';
import { filter } from 'rxjs';

@Component({
  selector: 'app-header',
  imports: [RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {

  private ruter = inject(Router);
  ulogovan: Korisnik | null = null;

  ngOnInit() {
    this.ucitajKorisnika();

    this.ruter.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe(() => {
      this.ucitajKorisnika();
    });
  }

  ucitajKorisnika() {
    const podaci = localStorage.getItem("user");
    this.ulogovan = podaci ? JSON.parse(podaci) : null;
  }

  odjava() {
    localStorage.removeItem("user");
    this.ulogovan = null;
    this.ruter.navigate(["/"]);
  }

}
