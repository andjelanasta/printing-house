import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { JavnaNabavka } from '../models/javna-nabavka';
import { Message } from '../models/message';


@Injectable({
  providedIn: 'root',
})
export class JavnaNabavkaService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/javne-nabavke";

  kreiraj(nabavka: JavnaNabavka) {
    return this.http.post<Message>(`${this.backPath}/kreiraj`, nabavka);
  }

  getPoKlijentu(klijentId: number) {
    return this.http.get<JavnaNabavka[]>(`${this.backPath}/klijent/${klijentId}`);
  }

  getById(id: number) {
    return this.http.get<JavnaNabavka>(`${this.backPath}/${id}`);
  }

  getOtvorene() {
    return this.http.get<JavnaNabavka[]>(`${this.backPath}/otvorene`);
  }

  posaljiPonudu(nabavkaId: number, stamparijaId: number, stavke: { stavkaNabavkeId: number, kolicina: number, cenaPoKomadu: number }[]) {
    return this.http.post<Message>(`${this.backPath}/${nabavkaId}/ponuda?stamparijaId=${stamparijaId}`, stavke);
  }

  getMojaPonuda(nabavkaId: number, stamparijaId: number) {
    return this.http.get<number | null>(`${this.backPath}/moja-ponuda/${nabavkaId}/${stamparijaId}`);
  }
}

export { JavnaNabavka };
