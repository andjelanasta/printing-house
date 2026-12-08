import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Korisnik } from '../models/korisnik';
import { Message } from '../models/message';

@Injectable({
  providedIn: 'root',
})
export class KorisnikService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/korisnici";

  login(korisnickoIme: string, lozinka: string) {
    return this.http.post<Korisnik>(`${this.backPath}/login`, { korisnickoIme, lozinka });
  }

  registracijaFizicko(formData: FormData) {
    return this.http.post<Message>(`${this.backPath}/registracija-fizicko`, formData);
  }

  registracijaPravnoLice(formData: FormData) {
  return this.http.post<Message>(`${this.backPath}/registracija-pravno-lice`, formData);
  }

  topStamparije() {
    return this.http.get<Korisnik[]>(`${this.backPath}/top-stamparije`);
  }

  getNaCekanju() {
    return this.http.get<Korisnik[]>(`${this.backPath}/na-cekanju`);
  }

  getSve() {
    return this.http.get<Korisnik[]>(`${this.backPath}/svi`);
  }

  promeniStatus(id: number, status: string) {
    return this.http.put<Message>(`${this.backPath}/${id}/status?status=${status}`, {});
  }

  obrisi(id: number) {
    return this.http.delete<Message>(`${this.backPath}/${id}`);
  }
//encodeURIComponent za spec karaktere
  zatraziResetLozinke(email: string) {
    return this.http.post<Message>(`http://localhost:8080/lozinka/zaboravljena?email=${encodeURIComponent(email)}`, {});
  }

  resetujLozinku(token: string, novaLozinka: string) {
    return this.http.post<Message>(
      `http://localhost:8080/lozinka/reset?token=${encodeURIComponent(token)}&novaLozinka=${encodeURIComponent(novaLozinka)}`, {}
    );
  }

  izmeniProfil(id: number, podaci: Korisnik) {
    return this.http.put<Message>(`${this.backPath}/${id}/profil`, podaci);
  }

  izmeniProfilnuSliku(id: number, formData: FormData) {
    return this.http.post<Message>(`${this.backPath}/${id}/profilna-slika`, formData);
  }

  getById(id: number) {
    return this.http.get<Korisnik>(`${this.backPath}/${id}`);
  }
  
}
