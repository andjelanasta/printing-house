import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Proizvod } from '../models/proizvod';
import { Message } from '../models/message';

@Injectable({
  providedIn: 'root',
})
export class ProizvodService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/proizvodi";

  getPoStampariji(stamparijaId: number) {
    return this.http.get<Proizvod[]>(`${this.backPath}/stamparija/${stamparijaId}`);
  }

  dodaj(formData: FormData) {
    return this.http.post<Message>(`${this.backPath}/dodaj`, formData);
  }

  obrisi(id: number) {
    return this.http.delete<Message>(`${this.backPath}/${id}`);
  }

  uvozIzJson(formData: FormData) {
    return this.http.post<Message>(`${this.backPath}/uvoz-json`, formData);
  }

  pretraga(tekst: string, kategorijaId: number | null, potkategorijaId: number | null,
          cenaOd: number | null, cenaDo: number | null, sortiranje: string) {
    let params = new URLSearchParams(); //URLSearchParams (ugrađen JS objekat) da lakse sastavim query string samo od parametara koji su stvarno postavljeni — alternativa bi bila da rucno spajamo stringove sa &, ali ovo je cistije(npr. dupli & ako neki parametar fali)
    if (tekst) params.set("tekst", tekst);
    if (kategorijaId) params.set("kategorijaId", kategorijaId.toString());
    if (potkategorijaId) params.set("potkategorijaId", potkategorijaId.toString());
    if (cenaOd != null) params.set("cenaOd", cenaOd.toString());
    if (cenaDo != null) params.set("cenaDo", cenaDo.toString());
    if (sortiranje) params.set("sortiranje", sortiranje);

    return this.http.get<Proizvod[]>(`${this.backPath}/pretraga?${params.toString()}`);
  }

  detalji(id: number) {
    return this.http.get<Proizvod>(`${this.backPath}/detalji/${id}`);
  }

  top(limit: number = 5) {
    return this.http.get<Proizvod[]>(`${this.backPath}/top?limit=${limit}`);
  }

  izmeni(id: number, formData: FormData) {
    return this.http.put<Message>(`${this.backPath}/${id}`, formData);
  }
  
}
