import { Routes } from '@angular/router';
import { Pocetna } from './pocetna/pocetna';
import { Registracija } from './registracija/registracija';
import { Admin } from './admin/admin';
import { Stampar } from './stampar/stampar';
import { Pretraga } from './pretraga/pretraga';
import { DetaljiProizvoda } from './detalji-proizvoda/detalji-proizvoda';
import { Korpa } from './korpa/korpa';
import { Klijent } from './klijent/klijent';
import { ZaboravljenaLozinka } from './zaboravljena-lozinka/zaboravljena-lozinka';
import { NovaLozinka } from './nova-lozinka/nova-lozinka';
import { AdminLogin } from './admin-login/admin-login';
import { authGuard, uloguGuard } from './auth-guard';
import { MojeNabavke } from './moje-nabavke/moje-nabavke';

export const routes: Routes = [
    { path: "", component: Pocetna },
    { path: "registracija", component: Registracija },
    { path: "admin-login", component: AdminLogin },
    { path: "zaboravljena-lozinka", component: ZaboravljenaLozinka },
    { path: "nova-lozinka", component: NovaLozinka },
    { path: "pretraga", component: Pretraga },
    { path: "proizvod/:id", component: DetaljiProizvoda },

    {
        path: "admin",
        component: Admin,
        canActivate: [uloguGuard],
        data: { uloge: ["ADMIN"] }
    },
    {
        path: "stampar",
        component: Stampar,
        canActivate: [uloguGuard],
        data: { uloge: ["STAMPAR"] }
    },
    {
        path: "klijent",
        component: Klijent,
        canActivate: [uloguGuard],
        data: { uloge: ["KLIJENT_FIZICKO", "KLIJENT_PRAVNO"] }
    },
    {
        path: "korpa",
        component: Korpa,
        canActivate: [uloguGuard],
        data: { uloge: ["KLIJENT_FIZICKO", "KLIJENT_PRAVNO"] }
    },
    {
        path: "moje-nabavke",
        component: MojeNabavke,
        canActivate: [uloguGuard],
        data: { uloge: ["KLIJENT_PRAVNO"] }
    },
];