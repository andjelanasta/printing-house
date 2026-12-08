import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Kategorija } from '../models/kategorija';
import { Message } from '../models/message';

@Injectable({
  providedIn: 'root',
})
export class KategorijaService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/kategorije";

  getSve() {
    return this.http.get<Kategorija[]>(this.backPath);
  }

  dodaj(k: Kategorija) {
    return this.http.post<Message>(this.backPath, k);
  }

  izmeni(id: number, k: Kategorija) {
    return this.http.put<Message>(`${this.backPath}/${id}`, k);
  }

  obrisi(id: number) {
    return this.http.delete<Message>(`${this.backPath}/${id}`);
  }
  
}
