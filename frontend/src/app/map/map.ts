import { Component, Input, OnInit, AfterViewInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import * as L from 'leaflet';

@Component({
  selector: 'app-map',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './map.html',
  styleUrls: ['./map.css']
})
export class MapComponent implements OnInit, AfterViewInit, OnChanges {

  @Input() latitude: number | null = null;
  @Input() longitude: number | null = null;
  @Input() naslovMarkera: string = "Lokacija";

  private map!: L.Map;
  private marker!: L.Marker;

  ngOnInit(): void {
    const iconDefault = L.icon({
      iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
      iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
      shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
      iconSize: [25, 41],
      iconAnchor: [12, 41],
      popupAnchor: [1, -34],
      tooltipAnchor: [16, -28],
      shadowSize: [41, 41]
    });
    L.Marker.prototype.options.icon = iconDefault;
  }

  ngAfterViewInit(): void {
    this.initMap();

    // Cim je mapa napravljena, "gurnemo" invalidateSize malo odlozeno -
    // element mozda jos nema konacne dimenzije u ovom tacnom trenutku
    // (Angular jos zavrsava layout), pa cekamo jedan "tick"
    setTimeout(() => this.map.invalidateSize(), 0);
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.map && (changes['latitude'] || changes['longitude'])) {
      // element je mozda upravo postao vidljiv (izasao iz [hidden]) -
      // moramo prvo da osvezimo velicinu, pa tek onda da pomerimo marker
      this.map.invalidateSize();
      this.postaviMarker();
    }
  }

  private initMap(): void {
    const pocetnaLat = this.latitude ?? 44.8125;
    const pocetnaLng = this.longitude ?? 20.4612;

    this.map = L.map('map').setView([pocetnaLat, pocetnaLng], this.latitude ? 15 : 13);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '© OpenStreetMap kontributori'
    }).addTo(this.map);

    if (this.latitude && this.longitude) {
      this.postaviMarker();
    }
  }

  private postaviMarker(): void {
    if (!this.map || this.latitude == null || this.longitude == null) return;

    this.map.setView([this.latitude, this.longitude], 15);

    if (this.marker) {
      this.map.removeLayer(this.marker);
    }

    this.marker = L.marker([this.latitude, this.longitude])
      .addTo(this.map)
      .bindPopup(`<b>${this.naslovMarkera}</b>`)
      .openPopup();
  }

  searchAddress(address: string): void {
    if (!address) {
      alert('Molimo unesite adresu!');
      return;
    }

    const url = `https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(address)}`;

    fetch(url)
      .then(response => response.json())
      .then(data => {
        if (data && data.length > 0) {
          const lat = parseFloat(data[0].lat);
          const lon = parseFloat(data[0].lon);
          const displayName = data[0].display_name;

          this.latitude = lat;
          this.longitude = lon;

          // Pre nego sto pomerimo marker, osvezavamo velicinu mape -
          // korisno ako je element u medjuvremenu promenio dimenzije/vidljivost
          this.map.invalidateSize();
          this.postaviMarker();

          if (this.marker) {
            this.marker.bindPopup(`<b>Pronađeno:</b><br>${displayName}`).openPopup();
          }
        } else {
          alert('Adresa nije pronađena. Pokušajte ponovo sa preciznijim unosom.');
        }
      })
      .catch(error => {
        console.error('Greška pri geokodiranju:', error);
        alert('Došlo je do greške prilikom pretrage adrese.');
      });
  }
}