export class StavkaFakture {
    id: number = 0;
    fakturaId: number = 0;
    proizvodId: number = 0;
    nazivProizvoda: string = "";
    kolicina: number = 1;
    boja: string = "";
    uslugaStampeId: number | null = null;
    nazivUsluge: string = "";
    tekstZaStampu: string = "";
    slikaZaStampu: string = "";
    cenaPoKomadu: number = 0;
    ukupnaCenaStavke: number = 0;
}

export class Faktura {
    id: number = 0;
    klijentId: number = 0;
    stamparijaId: number = 0;
    nazivStamparije: string = "";
    status: string = "";
    ukupanIznos: number = 0;
    datum: string = "";
    stavke: StavkaFakture[] = [];
}