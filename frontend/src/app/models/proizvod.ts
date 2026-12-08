export class UslugaStampe {
    id: number = 0;
    proizvodId: number = 0;
    tipStampe: string = "";
    dodatnaCenaPoKomadu: number = 0;
    maxSirinaMm: number | null = null;
    maxVisinaMm: number | null = null;
}

export class Proizvod {
    id: number = 0;
    sifra: string = "";
    naziv: string = "";
    opis: string = "";
    potkategorijaId: number = 0;
    nazivPotkategorije: string = "";
    nazivKategorije: string = "";
    stamparijaId: number = 0;
    jedinicnaCena: number = 0;
    kolicinaNaLageru: number = 0;
    slikaUrl: string = "";
    aktivan: boolean = true;
    boje: string[] = [];
    uslugeStampe: UslugaStampe[] = [];
}