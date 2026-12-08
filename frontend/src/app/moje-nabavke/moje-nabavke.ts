import { Component, inject, OnInit } from '@angular/core';

import { JavnaNabavka } from '../models/javna-nabavka';
import { JavnaNabavkaService } from '../services/javna-nabavka';

@Component({
  selector: 'app-moje-nabavke',
  imports: [],
  templateUrl: './moje-nabavke.html',
  styleUrl: './moje-nabavke.css',
})
export class MojeNabavke implements OnInit {

  private nabavkaService = inject(JavnaNabavkaService);

  nabavke: JavnaNabavka[] = [];

  ngOnInit() {
    const podaci = localStorage.getItem("user");
    if (!podaci) return;
    const ulogovan = JSON.parse(podaci);

    this.nabavkaService.getPoKlijentu(ulogovan.id).subscribe(data => this.nabavke = data);
  }

  preostaloVremena(n: JavnaNabavka): string {
    if (n.status !== "OTVORENA") return "-";
    const sada = new Date().getTime();
    const kraj = new Date(n.datumZatvaranja).getTime();
    const razlikaMs = kraj - sada;
    if (razlikaMs <= 0) return "Ističe uskoro (osveži stranu)";
    const minuti = Math.floor(razlikaMs / 60000);
    const sekunde = Math.floor((razlikaMs % 60000) / 1000);
    return `${minuti} min ${sekunde} sek`;
  }
}