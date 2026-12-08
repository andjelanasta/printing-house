import { Injectable } from '@angular/core';
import { StavkaFakture } from '../models/faktura';


// Prosirujem StavkaFakture sa stamparijaId, koji nam treba SAMO na frontendu
// da bismo znali kako da podelimo korpu po stampariji pre slanja narudzbine
export interface StavkaKorpe extends StavkaFakture {
    stamparijaId: number;
    slikaProizvoda: string;
}

@Injectable({
  providedIn: 'root',
})
export class KorpaService {

  private KLJUC = "korpa";

  getStavke(): StavkaKorpe[] {
    const podaci = localStorage.getItem(this.KLJUC);
    return podaci ? JSON.parse(podaci) : [];
  }

  dodajStavku(stavka: StavkaKorpe) {
    const stavke = this.getStavke();
    stavke.push(stavka);
    localStorage.setItem(this.KLJUC, JSON.stringify(stavke));
  }

  obrisiStavku(index: number) {
    const stavke = this.getStavke();
    stavke.splice(index, 1);
    localStorage.setItem(this.KLJUC, JSON.stringify(stavke));
  }

  isprazni() {
    localStorage.removeItem(this.KLJUC);
  }

  brojStavki(): number {
    return this.getStavke().length;
  }
}