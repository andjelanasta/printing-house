import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Statistika } from '../models/statistika';


@Injectable({
  providedIn: 'root',
})
export class StatistikaService {

  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/statistika";

  getOpsta() {
    return this.http.get<Statistika>(`${this.backPath}/opsta`);
  }

  getNarudzbinePoStatusu() {
    return this.http.get<{ [status: string]: number }>(`${this.backPath}/narudzbine-po-statusu`);
  }
}