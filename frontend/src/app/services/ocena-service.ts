import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Message } from '../models/message';


@Injectable({
  providedIn: 'root',
})
export class OcenaService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/ocene";

  getMojaOcena(proizvodId: number, klijentId: number) {
    return this.http.get<string | null>(`${this.backPath}/moja/${proizvodId}/${klijentId}`);
  }

  getBrojOcena(proizvodId: number) {
    return this.http.get<number[]>(`${this.backPath}/broj/${proizvodId}`);
  }

  postaviOcenu(proizvodId: number, klijentId: number, tip: string) {
    return this.http.post<Message>(
      `${this.backPath}/postavi?proizvodId=${proizvodId}&klijentId=${klijentId}&tip=${tip}`, {}
    );
  }
}