import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Faktura } from '../models/faktura';
import { Message } from '../models/message';


@Injectable({
  providedIn: 'root',
})
export class FakturaService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/fakture";

  poruci(faktura: Faktura) {
    return this.http.post<Message>(`${this.backPath}/poruci`, faktura);
  }

  getPoKlijentu(klijentId: number) {
    return this.http.get<Faktura[]>(`${this.backPath}/klijent/${klijentId}`);
  }

  getPoStampariji(stamparijaId: number) {
    return this.http.get<Faktura[]>(`${this.backPath}/stamparija/${stamparijaId}`);
  }

  promeniStatus(id: number, status: string) {
    return this.http.put<Message>(`${this.backPath}/${id}/status?status=${status}`, {});
  }
}