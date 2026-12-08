import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Proizvod } from '../models/proizvod';
import { Kategorija } from '../models/kategorija';
import { Potkategorija } from '../models/potkategorija';
import { ProizvodService } from '../services/proizvod-service';
import { KategorijaService } from '../services/kategorija-service';
import { PotkategorijaService } from '../services/potkategorija-service';

@Component({
  selector: 'app-pretraga',
  imports: [FormsModule, RouterLink],
  templateUrl: './pretraga.html',
  styleUrl: './pretraga.css',
})
export class Pretraga implements OnInit {

  private proizvodService = inject(ProizvodService);
  private kategorijaService = inject(KategorijaService);
  private potkategorijaService = inject(PotkategorijaService);

  proizvodi: Proizvod[] = [];
  kategorije: Kategorija[] = [];
  potkategorije: Potkategorija[] = [];
  potkategorijeFiltrirane: Potkategorija[] = [];

  tekst = "";
  izabranaKategorijaId = 0;
  izabranaPotkategorijaId = 0;
  sortiranje = "";

  cenaOd: number | null = null;
  cenaDo: number | null = null;

  ngOnInit() {
    this.kategorijaService.getSve().subscribe(data => this.kategorije = data);
    this.potkategorijaService.getSve().subscribe(data => this.potkategorije = data);
    this.pretrazi();
  }

  onKategorijaChange() {
    this.potkategorijeFiltrirane = this.potkategorije.filter(p => p.kategorijaId === +this.izabranaKategorijaId);
    this.izabranaPotkategorijaId = 0;
  }

  pretrazi() {
    const kategorijaId = this.izabranaKategorijaId || null;
    const potkategorijaId = this.izabranaPotkategorijaId || null;

    this.proizvodService.pretraga(this.tekst, kategorijaId, potkategorijaId, this.cenaOd, this.cenaDo, this.sortiranje)
      .subscribe(data => this.proizvodi = data);
  }
}