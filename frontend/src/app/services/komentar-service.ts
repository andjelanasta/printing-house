import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Komentar } from '../models/komentar';
import { Message } from '../models/message';


@Injectable({
  providedIn: 'root',
})
export class KomentarService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/komentari";

  getPoProizvodu(proizvodId: number) {
    return this.http.get<Komentar[]>(`${this.backPath}/proizvod/${proizvodId}`);
  }

  dodaj(k: Komentar) {
    return this.http.post<Message>(this.backPath, k);
  }

  obrisi(id: number) {
    return this.http.delete<Message>(`${this.backPath}/${id}`);
  }
}