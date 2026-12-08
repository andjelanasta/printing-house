import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

function ucitajKorisnika() {
  const podaci = localStorage.getItem("user");
  return podaci ? JSON.parse(podaci) : null;
}

export const authGuard: CanActivateFn = (route, state) => {
  const ruter = inject(Router);
  const korisnik = ucitajKorisnika();

  if (!korisnik) {
    ruter.navigate(["/"]);
    return false;
  }
  return true;
};

export const uloguGuard: CanActivateFn = (route, state) => {
  const ruter = inject(Router);
  const korisnik = ucitajKorisnika();

  console.log("GUARD SE POKRENUO, korisnik:", korisnik);
  console.log("Dozvoljene uloge:", route.data["uloge"]);

  if (!korisnik) {
    console.log("NEMA KORISNIKA, redirekcija");
    ruter.navigate(["/"]);
    return false;
  }

  const dozvoljeneUloge: string[] = route.data["uloge"] || [];
  if (!dozvoljeneUloge.includes(korisnik.tipKorisnika)) {
    console.log("ULOGA NIJE DOZVOLJENA:", korisnik.tipKorisnika, "nije u", dozvoljeneUloge);
    ruter.navigate(["/"]);
    return false;
  }

  console.log("GUARD PROLAZI OK");
  return true;
};