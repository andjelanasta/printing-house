import { Component, inject } from '@angular/core';
import { ProizvodService } from '../services/proizvod-service';
import { KategorijaService } from '../services/kategorija-service';
import { PotkategorijaService } from '../services/potkategorija-service';
import { Korisnik } from '../models/korisnik';
import { Proizvod } from '../models/proizvod';
import { Kategorija } from '../models/kategorija';
import { Potkategorija } from '../models/potkategorija';
import { FormsModule } from '@angular/forms';
import { FakturaService } from '../services/faktura-service';
import { Faktura } from '../models/faktura';
import { DatePipe } from '@angular/common';
import { KorisnikService } from '../services/korisnik-service';
import { JavnaNabavkaService } from '../services/javna-nabavka';
import { JavnaNabavka } from '../models/javna-nabavka';
import { MapComponent } from '../map/map';


@Component({
  selector: 'app-stampar',
  imports: [FormsModule, DatePipe, MapComponent],
  templateUrl: './stampar.html',
  styleUrl: './stampar.css',
})
export class Stampar {

  private proizvodService = inject(ProizvodService);
  private kategorijaService = inject(KategorijaService);
  private potkategorijaService = inject(PotkategorijaService);
  private fakturaService = inject(FakturaService);
  private korisnikService = inject(KorisnikService);
  fakture: Faktura[] = [];

  statusi = ["NARUCENO", "PLACENO", "U_STAMPI", "ISPORUCENO", "PRIMLJENO", "OTKAZANO"];


  ulogovan: Korisnik | null = null;
  proizvodi: Proizvod[] = [];
  kategorije: Kategorija[] = [];
  potkategorije: Potkategorija[] = [];
  potkategorijeFiltrirane: Potkategorija[] = [];

  // forma za rucno dodavanje
  sifra = "";
  naziv = "";
  opis = "";
  izabranaKategorijaId = 0;
  izabranaPotkategorijaId = 0;
  jedinicnaCena = 0;
  kolicinaNaLageru = 0;
  boje = "";
  slikaFajl: File | null = null;

  jsonFajl: File | null = null;

  poruka = "";
  greska = false;

  //dopuna za izmenu profila
  editIme = "";
  editPrezime = "";
  editTelefon = "";
  editEmail = "";
  editNazivInstitucije = "";
  editAdresa = "";
  editModProfil = false;

  izmenaProizvodaId: number | null = null;
  izmSifra = "";
  izmNaziv = "";
  izmOpis = "";
  izmPotkategorijaId = 0;
  izmJedinicnaCena = 0;
  izmKolicinaNaLageru = 0;
  izmBoje = "";

  private nabavkaService = inject(JavnaNabavkaService);

  otvoreneNabavke: JavnaNabavka[] = [];
  ponudaZaNabavkuId: number | null = null;
  ceneStavki: { [stavkaId: number]: number } = {};

  ngOnInit() {
    console.log("STAMPAR KOMPONENTA SE UCITAVA");
  
    const podaci = localStorage.getItem("user");
    this.ulogovan = podaci ? JSON.parse(podaci) : null;

    if (!this.ulogovan || this.ulogovan.tipKorisnika !== "STAMPAR") {
      console.log("STAMPAR: nema ulogovanog ili nije stampar, izlazim");
      return;
    }

    console.log("STAMPAR: prosao proveru, ucitavam podatke");

    this.ucitajProizvode();
    this.kategorijaService.getSve().subscribe(data => this.kategorije = data);
    this.potkategorijaService.getSve().subscribe(data => this.potkategorije = data);
    this.ucitajFakture();
    this.ucitajOtvoreneNabavke();
    this.popuniFormuProfila();

    console.log("STAMPAR: ngOnInit zavrsen");
  }

  ucitajProizvode() {
    if (!this.ulogovan) return;
    this.proizvodService.getPoStampariji(this.ulogovan.id).subscribe(data => this.proizvodi = data);
  }

  onKategorijaChange() {
    this.potkategorijeFiltrirane = this.potkategorije.filter(p => p.kategorijaId === +this.izabranaKategorijaId);
    this.izabranaPotkategorijaId = 0;
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.slikaFajl = input.files[0];
    }
  }

  onJsonSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.jsonFajl = input.files[0];
    }
  }

  dodajProizvod() {
    if (!this.ulogovan) return;
    if (!this.naziv || !this.izabranaPotkategorijaId || !this.jedinicnaCena) {
      this.poruka = "Popunite naziv, potkategoriju i cenu.";
      this.greska = true;
      return;
    }

    const formData = new FormData();
    formData.append("sifra", this.sifra);
    formData.append("naziv", this.naziv);
    formData.append("opis", this.opis);
    formData.append("potkategorijaId", this.izabranaPotkategorijaId.toString());
    formData.append("stamparijaId", this.ulogovan.id.toString());
    formData.append("jedinicnaCena", this.jedinicnaCena.toString());
    formData.append("kolicinaNaLageru", this.kolicinaNaLageru.toString());
    formData.append("boje", this.boje);
    if (this.slikaFajl) {
      formData.append("slika", this.slikaFajl);
    }

    this.proizvodService.dodaj(formData).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.resetujFormu();
        this.ucitajProizvode();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri dodavanju.";
        this.greska = true;
      }
    });
  }

  resetujFormu() {
    this.sifra = ""; this.naziv = ""; this.opis = "";
    this.izabranaKategorijaId = 0; this.izabranaPotkategorijaId = 0;
    this.jedinicnaCena = 0; this.kolicinaNaLageru = 0; this.boje = "";
    this.slikaFajl = null;
  }

  obrisiProizvod(id: number) {
    if (!confirm("Obrisati proizvod?")) return;
    this.proizvodService.obrisi(id).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ucitajProizvode();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri brisanju.";
        this.greska = true;
      }
    });
  }

  uvezi() {
    if (!this.ulogovan || !this.jsonFajl) {
      this.poruka = "Izaberite JSON fajl.";
      this.greska = true;
      return;
    }
    const formData = new FormData();
    formData.append("stamparijaId", this.ulogovan.id.toString());
    formData.append("jsonFajl", this.jsonFajl);

    this.proizvodService.uvozIzJson(formData).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.jsonFajl = null;
        this.ucitajProizvode();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri uvozu.";
        this.greska = true;
      }
    });
  }

  ucitajFakture() {
    if (!this.ulogovan) return;
    this.fakturaService.getPoStampariji(this.ulogovan.id).subscribe(data => this.fakture = data);
  } 

  promeniStatus(fakturaId: number, noviStatus: string) {
    this.fakturaService.promeniStatus(fakturaId, noviStatus).subscribe({
      next: () => this.ucitajFakture(),
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri promeni statusa.";
        this.greska = true;
      }
    });
  }

  popuniFormuProfila() {
    if (!this.ulogovan) return;
    this.editIme = this.ulogovan.ime;
    this.editPrezime = this.ulogovan.prezime;
    this.editTelefon = this.ulogovan.telefon;
    this.editEmail = this.ulogovan.email;
    this.editNazivInstitucije = this.ulogovan.nazivInstitucije;
    this.editAdresa = this.ulogovan.adresa;
  }

  ukljuciEditProfil() {
    this.editModProfil = true;
    this.popuniFormuProfila();
  }

  sacuvajProfil() {
    if (!this.ulogovan) return;

    const podaciZaSlanje = {
      ...this.ulogovan,
      ime: this.editIme,
      prezime: this.editPrezime,
      telefon: this.editTelefon,
      email: this.editEmail,
      nazivInstitucije: this.editNazivInstitucije,
      adresa: this.editAdresa
    };

    this.korisnikService.izmeniProfil(this.ulogovan.id, podaciZaSlanje).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.editModProfil = false;

        // Ucitavamo korisnika ponovo da dobijemo NOVE koordinate koje je backend izracunao
        this.korisnikService.getById(this.ulogovan!.id).subscribe(azurirani => {
          this.ulogovan = azurirani;
          localStorage.setItem("user", JSON.stringify(azurirani));
        });
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri izmeni.";
        this.greska = true;
      }
    });
  }

  pocniIzmenuProizvoda(p: Proizvod) {
    this.izmenaProizvodaId = p.id;
    this.izmSifra = p.sifra;
    this.izmNaziv = p.naziv;
    this.izmOpis = p.opis;
    this.izmPotkategorijaId = p.potkategorijaId;
    this.izmJedinicnaCena = p.jedinicnaCena;
    this.izmKolicinaNaLageru = p.kolicinaNaLageru;
    this.izmBoje = p.boje.join(",");
  }

  otkaziIzmenuProizvoda() {
    this.izmenaProizvodaId = null;
  }

  sacuvajIzmenuProizvoda() {
    if (this.izmenaProizvodaId === null) return;

    const formData = new FormData();
    formData.append("sifra", this.izmSifra);
    formData.append("naziv", this.izmNaziv);
    formData.append("opis", this.izmOpis);
    formData.append("potkategorijaId", this.izmPotkategorijaId.toString());
    formData.append("jedinicnaCena", this.izmJedinicnaCena.toString());
    formData.append("kolicinaNaLageru", this.izmKolicinaNaLageru.toString());
    formData.append("boje", this.izmBoje);

    this.proizvodService.izmeni(this.izmenaProizvodaId, formData).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.izmenaProizvodaId = null;
        this.ucitajProizvode();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri izmeni.";
        this.greska = true;
      }
    });
  }


  ucitajOtvoreneNabavke() {
    this.nabavkaService.getOtvorene().subscribe(data => this.otvoreneNabavke = data);
  }

  pocniPonudu(n: JavnaNabavka) {
    this.ponudaZaNabavkuId = n.id;
    this.ceneStavki = {};
    n.stavke.forEach(s => this.ceneStavki[s.id] = 0);
  }

  posaljiPonudu(n: JavnaNabavka) {
    if (!this.ulogovan) return;

    const stavke = n.stavke.map(s => ({
      stavkaNabavkeId: s.id,
      kolicina: s.kolicina,
      cenaPoKomadu: this.ceneStavki[s.id] || 0
    }));

    this.nabavkaService.posaljiPonudu(n.id, this.ulogovan.id, stavke).subscribe({
      next: (data) => {
        this.poruka = data.message;
        this.greska = false;
        this.ponudaZaNabavkuId = null;
        this.ucitajOtvoreneNabavke();
      },
      error: (err) => {
        this.poruka = err.error?.message || "Greška pri slanju ponude.";
        this.greska = true;
      }
    });
  }
}
