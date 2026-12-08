import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class TestService {
  
  private http = inject(HttpClient);
  private backPath = "http://localhost:8080/test";

  brojStamparija(){
    return this.http.get<number>(`${this.backPath}/broj-stamparija`);
  }
}
