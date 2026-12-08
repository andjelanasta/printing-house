import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Potkategorija } from '../models/potkategorija';
import { Message } from '../models/message';

@Injectable({
  providedIn: 'root',
})
export class PotkategorijaService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/potkategorije";

  getSve() {
    return this.http.get<Potkategorija[]>(this.backPath);
  }

  dodaj(p: Potkategorija) {
    return this.http.post<Message>(this.backPath, p);
  }

  izmeni(id: number, p: Potkategorija) {
    return this.http.put<Message>(`${this.backPath}/${id}`, p);
  }

  obrisi(id: number) {
    return this.http.delete<Message>(`${this.backPath}/${id}`);
  }
  
}
