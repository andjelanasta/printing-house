export class StavkaNabavke {
    id: number = 0;
    javnaNabavkaId: number = 0;
    nazivProizvoda: string = "";
    kolicina: number = 1;
}

export class JavnaNabavka {
    id: number = 0;
    klijentId: number = 0;
    nazivKlijenta: string = "";
    datumOtvaranja: string = "";
    datumZatvaranja: string = "";
    status: string = "";
    stamparijaPobednikId: number | null = null;
    nazivPobednika: string = "";
    fakturaId: number | null = null;
    stavke: StavkaNabavke[] = [];
}