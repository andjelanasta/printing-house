-- ============================================================
-- PRINTING HOUSE - kompletna baza podataka (sema + test podaci)
-- ============================================================

DROP DATABASE IF EXISTS printing_house;
CREATE DATABASE printing_house
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE printing_house;

SET SQL_SAFE_UPDATES = 0;

-- ============================================================
-- SEMA
-- ============================================================

-- ========== KORISNICI ==========
CREATE TABLE korisnik (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    korisnicko_ime VARCHAR(50) NOT NULL UNIQUE,
    lozinka VARCHAR(255) NOT NULL,
    ime VARCHAR(100) NOT NULL,
    prezime VARCHAR(100) NOT NULL,
    telefon VARCHAR(30),
    email VARCHAR(150) NOT NULL UNIQUE,
    profilna_slika VARCHAR(255) DEFAULT 'default_profile_image.jpg',
    tip_korisnika ENUM('KLIJENT_FIZICKO', 'KLIJENT_PRAVNO', 'STAMPAR', 'ADMIN') NOT NULL,
    status ENUM('NA_CEKANJU', 'ODOBREN', 'ODBIJEN') NOT NULL DEFAULT 'ODOBREN',

    naziv_institucije VARCHAR(200),
    adresa VARCHAR(255),
    maticni_broj CHAR(8) UNIQUE,
    pib CHAR(9) UNIQUE,

    latitude DOUBLE,
    longitude DOUBLE,

    datum_registracije DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ========== RESET LOZINKE ==========
CREATE TABLE password_reset_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    korisnik_id BIGINT NOT NULL,
    datum_isteka DATETIME NOT NULL,
    iskoriscen BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (korisnik_id) REFERENCES korisnik(id) ON DELETE CASCADE
);

-- ========== KATEGORIJE ==========
CREATE TABLE kategorija (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE potkategorija (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL,
    kategorija_id BIGINT NOT NULL,
    FOREIGN KEY (kategorija_id) REFERENCES kategorija(id) ON DELETE CASCADE,
    UNIQUE KEY uq_potkat (naziv, kategorija_id)
);

-- ========== PROIZVODI ==========
CREATE TABLE proizvod (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sifra VARCHAR(50),
    naziv VARCHAR(200) NOT NULL,
    opis TEXT,
    potkategorija_id BIGINT NOT NULL,
    stamparija_id BIGINT NOT NULL,
    jedinicna_cena DECIMAL(10,2) NOT NULL,
    kolicina_na_lageru INT NOT NULL DEFAULT 0,
    slika_url VARCHAR(255),
    aktivan BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (potkategorija_id) REFERENCES potkategorija(id),
    FOREIGN KEY (stamparija_id) REFERENCES korisnik(id) ON DELETE CASCADE
);

CREATE TABLE proizvod_dodatna_slika (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proizvod_id BIGINT NOT NULL,
    url VARCHAR(255) NOT NULL,
    FOREIGN KEY (proizvod_id) REFERENCES proizvod(id) ON DELETE CASCADE
);

CREATE TABLE proizvod_boja (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proizvod_id BIGINT NOT NULL,
    boja VARCHAR(50) NOT NULL,
    FOREIGN KEY (proizvod_id) REFERENCES proizvod(id) ON DELETE CASCADE
);

CREATE TABLE usluga_stampe (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proizvod_id BIGINT NOT NULL,
    tip_stampe VARCHAR(150) NOT NULL,
    dodatna_cena_po_komadu DECIMAL(10,2) NOT NULL,
    max_sirina_mm INT,
    max_visina_mm INT,
    FOREIGN KEY (proizvod_id) REFERENCES proizvod(id) ON DELETE CASCADE
);

-- ========== LAJK/DISLAJK I KOMENTARI ==========
CREATE TABLE ocena_proizvoda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proizvod_id BIGINT NOT NULL,
    klijent_id BIGINT NOT NULL,
    tip ENUM('LIKE', 'DISLIKE') NOT NULL,
    datum DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (proizvod_id) REFERENCES proizvod(id) ON DELETE CASCADE,
    FOREIGN KEY (klijent_id) REFERENCES korisnik(id) ON DELETE CASCADE,
    UNIQUE KEY uq_ocena (proizvod_id, klijent_id)
);

CREATE TABLE komentar (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proizvod_id BIGINT NOT NULL,
    klijent_id BIGINT NOT NULL,
    tekst TEXT NOT NULL,
    datum DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (proizvod_id) REFERENCES proizvod(id) ON DELETE CASCADE,
    FOREIGN KEY (klijent_id) REFERENCES korisnik(id) ON DELETE CASCADE
);

-- ========== FAKTURE I NARUDZBINE ==========
CREATE TABLE faktura (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    klijent_id BIGINT NOT NULL,
    stamparija_id BIGINT NOT NULL,
    status ENUM('NARUCENO','PLACENO','U_STAMPI','ISPORUCENO','PRIMLJENO','OTKAZANO') NOT NULL DEFAULT 'NARUCENO',
    ukupan_iznos DECIMAL(10,2) NOT NULL,
    datum DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (klijent_id) REFERENCES korisnik(id),
    FOREIGN KEY (stamparija_id) REFERENCES korisnik(id)
);

CREATE TABLE stavka_fakture (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    faktura_id BIGINT NOT NULL,
    proizvod_id BIGINT NULL,
    kolicina INT NOT NULL,
    boja VARCHAR(50),
    usluga_stampe_id BIGINT,
    tekst_za_stampu VARCHAR(255),
    slika_za_stampu VARCHAR(255),
    cena_po_komadu DECIMAL(10,2) NOT NULL,
    ukupna_cena_stavke DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (faktura_id) REFERENCES faktura(id) ON DELETE CASCADE,
    FOREIGN KEY (proizvod_id) REFERENCES proizvod(id),
    FOREIGN KEY (usluga_stampe_id) REFERENCES usluga_stampe(id)
);

-- ========== JAVNE NABAVKE I LICITACIJE ==========
CREATE TABLE javna_nabavka (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    klijent_id BIGINT NOT NULL,
    datum_otvaranja DATETIME DEFAULT CURRENT_TIMESTAMP,
    datum_zatvaranja DATETIME NOT NULL,
    status ENUM('OTVORENA', 'ZATVORENA') NOT NULL DEFAULT 'OTVORENA',
    stamparija_pobednik_id BIGINT,
    faktura_id BIGINT,
    FOREIGN KEY (klijent_id) REFERENCES korisnik(id),
    FOREIGN KEY (stamparija_pobednik_id) REFERENCES korisnik(id),
    FOREIGN KEY (faktura_id) REFERENCES faktura(id)
);

CREATE TABLE stavka_nabavke (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    javna_nabavka_id BIGINT NOT NULL,
    naziv_proizvoda VARCHAR(200) NOT NULL,
    kolicina INT NOT NULL,
    FOREIGN KEY (javna_nabavka_id) REFERENCES javna_nabavka(id) ON DELETE CASCADE
);

CREATE TABLE ponuda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    javna_nabavka_id BIGINT NOT NULL,
    stamparija_id BIGINT NOT NULL,
    ukupna_cena DECIMAL(10,2) NOT NULL,
    datum DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (javna_nabavka_id) REFERENCES javna_nabavka(id) ON DELETE CASCADE,
    FOREIGN KEY (stamparija_id) REFERENCES korisnik(id),
    UNIQUE KEY uq_ponuda (javna_nabavka_id, stamparija_id)
);

CREATE TABLE stavka_ponude (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ponuda_id BIGINT NOT NULL,
    stavka_nabavke_id BIGINT NOT NULL,
    cena_po_komadu DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (ponuda_id) REFERENCES ponuda(id) ON DELETE CASCADE,
    FOREIGN KEY (stavka_nabavke_id) REFERENCES stavka_nabavke(id) ON DELETE CASCADE
);

-- ============================================================
-- TEST PODACI
-- ============================================================

-- ====== KORISNICI ======

-- admin / Admin123!
INSERT INTO korisnik (korisnicko_ime, lozinka, ime, prezime, email, tip_korisnika, status)
VALUES ('admin', '$2b$10$ThuYxGQ7mqst8Y5sUonSL.5ewbZsPkNTTMY8mDCy0bQc548UP3bz2', 'Admin', 'Administrator', 'admin@printinghouse.com', 'ADMIN', 'ODOBREN');

-- stamparija1 / Stampar1!, stamparija2 / Stampar2!
INSERT INTO korisnik (korisnicko_ime, lozinka, ime, prezime, telefon, email, profilna_slika, tip_korisnika, status, naziv_institucije, adresa, maticni_broj, pib)
VALUES
('stamparija1', '$2b$10$TDFdJcI.3232yHtRCVQroeA6mFX2ngV9vmbDiEaxkYPICR.WxSp8C', 'Marko', 'Markovic', '0641111111', 'stamparija1@test.com', 'default_profile_image.jpg', 'STAMPAR', 'ODOBREN', 'Copy Studio Kumanovska', 'Kumanovska 12, Beograd', '11111111', '111111111'),
('stamparija2', '$2b$10$Kl0W71eJgIQj8Y30lbo7pOV4zW6Yc.HPa/L/YiPVnkZLV.pFR7JTW', 'Ana', 'Anic', '0642222222', 'stamparija2@test.com', 'default_profile_image.jpg', 'STAMPAR', 'ODOBREN', 'PrintMax Novi Sad', 'Bulevar Oslobodjenja 55, Novi Sad', '22222222', '222222222');

-- klijent1 / Klijent1!, klijent2 / Klijent2!  (fizicka lica)
INSERT INTO korisnik (korisnicko_ime, lozinka, ime, prezime, telefon, email, profilna_slika, tip_korisnika, status)
VALUES
('klijent1', '$2b$10$6sdMCNWV7iUJCpoNUbMoROgR8nPiARThIUOWwZ19lLep.nv720u5m', 'Pera', 'Peric', '0643333333', 'klijent1@test.com', 'default_profile_image.jpg', 'KLIJENT_FIZICKO', 'ODOBREN'),
('klijent2', '$2b$10$zUlqKuvNQC81ORMZDsS1/uFeoJIH3rFT7Z8P6L3SyP5ZyLwiPX/oa', 'Mila', 'Milic', '0644444444', 'klijent2@test.com', 'default_profile_image.jpg', 'KLIJENT_FIZICKO', 'ODOBREN');

-- pravno1 / Klijent1!  (pravno lice, za testiranje javnih nabavki/licitacija)
INSERT INTO korisnik (korisnicko_ime, lozinka, ime, prezime, telefon, email, profilna_slika, tip_korisnika, status, naziv_institucije, adresa, maticni_broj, pib)
VALUES
('pravno1', '$2b$10$6sdMCNWV7iUJCpoNUbMoROgR8nPiARThIUOWwZ19lLep.nv720u5m', 'Jelena', 'Jovic', '0646666666', 'pravno1@test.com', 'default_profile_image.jpg', 'KLIJENT_PRAVNO', 'ODOBREN', 'Osnovna skola Vuk Karadzic', 'Nemanjina 5, Beograd', '33333333', '333333333');

-- novi_klijent / Klijent1!  (status NA_CEKANJU, za testiranje admin odobravanja)
INSERT INTO korisnik (korisnicko_ime, lozinka, ime, prezime, telefon, email, profilna_slika, tip_korisnika, status)
VALUES
('novi_klijent', '$2b$10$6sdMCNWV7iUJCpoNUbMoROgR8nPiARThIUOWwZ19lLep.nv720u5m', 'Jovan', 'Jovanovic', '0645555555', 'novi@test.com', 'default_profile_image.jpg', 'KLIJENT_FIZICKO', 'NA_CEKANJU');

-- ====== KATEGORIJE I POTKATEGORIJE ======

INSERT INTO kategorija (naziv) VALUES
('Kreativne štampe'),
('Štampa velikih formata'),
('Kancelarijski materijal');

SET @kat_kreativne = (SELECT id FROM kategorija WHERE naziv = 'Kreativne štampe');
SET @kat_veliki = (SELECT id FROM kategorija WHERE naziv = 'Štampa velikih formata');
SET @kat_kancelarija = (SELECT id FROM kategorija WHERE naziv = 'Kancelarijski materijal');

INSERT INTO potkategorija (naziv, kategorija_id) VALUES
('Štampa na majicama', @kat_kreativne),
('Šolje', @kat_kreativne),
('Rollups', @kat_veliki),
('Baneri', @kat_veliki),
('Vizit karte', @kat_kancelarija),
('Flajeri', @kat_kancelarija);

SET @pk_majice = (SELECT id FROM potkategorija WHERE naziv = 'Štampa na majicama');
SET @pk_solje = (SELECT id FROM potkategorija WHERE naziv = 'Šolje');
SET @pk_rollup = (SELECT id FROM potkategorija WHERE naziv = 'Rollups');
SET @pk_baneri = (SELECT id FROM potkategorija WHERE naziv = 'Baneri');
SET @pk_vizitkarte = (SELECT id FROM potkategorija WHERE naziv = 'Vizit karte');
SET @pk_flajeri = (SELECT id FROM potkategorija WHERE naziv = 'Flajeri');

SET @stamparija1 = (SELECT id FROM korisnik WHERE korisnicko_ime = 'stamparija1');
SET @stamparija2 = (SELECT id FROM korisnik WHERE korisnicko_ime = 'stamparija2');

-- ====== PROIZVODI (stamparija1) ======

INSERT INTO proizvod (sifra, naziv, opis, potkategorija_id, stamparija_id, jedinicna_cena, kolicina_na_lageru)
VALUES
('PR-001', 'Pamučna Polo Majica', 'Kvalitetna pamučna polo majica 180g/m2, pogodna za brendiranje.', @pk_majice, @stamparija1, 1200.00, 150),
('PR-002', 'Keramička šolja 330ml', 'Bela keramička šolja visokog sjaja, idealna za sublimaciju.', @pk_solje, @stamparija1, 320.00, 500),
('PR-003', 'Promotivni Roll-up Baner 85x200cm', 'Lagan aluminijumski mehanizam sa torbom i štampom.', @pk_rollup, @stamparija1, 4500.00, 20),
('PR-004', 'Vizit karte 300g mat', 'Kutija od 100 komada, mat lamininacija.', @pk_vizitkarte, @stamparija1, 1800.00, 40);

-- ====== PROIZVODI (stamparija2) ======

INSERT INTO proizvod (sifra, naziv, opis, potkategorija_id, stamparija_id, jedinicna_cena, kolicina_na_lageru)
VALUES
('NS-001', 'Pamučna majica kratkih rukava', 'Unisex kroj, 100% pamuk, pogodna za digitalnu štampu.', @pk_majice, @stamparija2, 990.00, 200),
('NS-002', 'Baner PVC 440g', 'Spoljni baner otporan na vremenske uslove, cena po m2.', @pk_baneri, @stamparija2, 1500.00, 100),
('NS-003', 'Flajeri A5 170g', 'Kutija od 500 komada, sjajna lamininacija.', @pk_flajeri, @stamparija2, 2200.00, 60),
('NS-004', 'Šolja sa dve boje', 'Šolja sa unutrašnjom i spoljnom bojenom stranom.', @pk_solje, @stamparija2, 380.00, 300);

-- ====== BOJE ======

INSERT INTO proizvod_boja (proizvod_id, boja)
SELECT id, 'Bela' FROM proizvod WHERE sifra = 'PR-001'
UNION ALL SELECT id, 'Crna' FROM proizvod WHERE sifra = 'PR-001'
UNION ALL SELECT id, 'Tamno plava' FROM proizvod WHERE sifra = 'PR-001'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'PR-002'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'PR-003'
UNION ALL SELECT id, 'Crna' FROM proizvod WHERE sifra = 'PR-003'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'PR-004'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'NS-001'
UNION ALL SELECT id, 'Siva' FROM proizvod WHERE sifra = 'NS-001'
UNION ALL SELECT id, 'Crvena' FROM proizvod WHERE sifra = 'NS-001'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'NS-002'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'NS-003'
UNION ALL SELECT id, 'Bela' FROM proizvod WHERE sifra = 'NS-004'
UNION ALL SELECT id, 'Plava' FROM proizvod WHERE sifra = 'NS-004';

-- ====== USLUGE ŠTAMPE ======

INSERT INTO usluga_stampe (proizvod_id, tip_stampe, dodatna_cena_po_komadu, max_sirina_mm, max_visina_mm)
SELECT id, 'Direktna štampa na tekstil (DTG)', 350.00, 300, 400 FROM proizvod WHERE sifra = 'PR-001'
UNION ALL SELECT id, 'Sito preslikač', 200.00, 280, 350 FROM proizvod WHERE sifra = 'PR-001'
UNION ALL SELECT id, 'Sublimaciona štampa', 150.00, 200, 85 FROM proizvod WHERE sifra = 'PR-002'
UNION ALL SELECT id, 'Eko-solventna štampa visoke rezolucije', 800.00, 850, 2000 FROM proizvod WHERE sifra = 'PR-003'
UNION ALL SELECT id, 'Digitalna štampa', 50.00, 90, 55 FROM proizvod WHERE sifra = 'PR-004'
UNION ALL SELECT id, 'DTG štampa', 300.00, 300, 400 FROM proizvod WHERE sifra = 'NS-001'
UNION ALL SELECT id, 'Eko-solventna štampa', 700.00, 4400, 3000 FROM proizvod WHERE sifra = 'NS-002'
UNION ALL SELECT id, 'Ofset štampa', 40.00, 148, 210 FROM proizvod WHERE sifra = 'NS-003'
UNION ALL SELECT id, 'Sublimaciona štampa', 160.00, 200, 85 FROM proizvod WHERE sifra = 'NS-004';

-- ====== JAVNA NABAVKA (test primer, sa jednom ponudom, jos otvorena) ======

SET @pravno1 = (SELECT id FROM korisnik WHERE korisnicko_ime = 'pravno1');

INSERT INTO javna_nabavka (klijent_id, datum_otvaranja, datum_zatvaranja, status)
VALUES (@pravno1, NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY), 'OTVORENA');

SET @nabavka1 = LAST_INSERT_ID();

INSERT INTO stavka_nabavke (javna_nabavka_id, naziv_proizvoda, kolicina)
VALUES
(@nabavka1, 'Majice sa logom škole', 100),
(@nabavka1, 'Flajeri za dan škole', 300);

INSERT INTO ponuda (javna_nabavka_id, stamparija_id, ukupna_cena)
VALUES (@nabavka1, @stamparija1, 95000.00);

SET @ponuda1 = LAST_INSERT_ID();

INSERT INTO stavka_ponude (ponuda_id, stavka_nabavke_id, cena_po_komadu)
SELECT @ponuda1, id, 800.00 FROM stavka_nabavke WHERE javna_nabavka_id = @nabavka1 AND naziv_proizvoda = 'Majice sa logom škole'
UNION ALL
SELECT @ponuda1, id, 100.00 FROM stavka_nabavke WHERE javna_nabavka_id = @nabavka1 AND naziv_proizvoda = 'Flajeri za dan škole';

SET SQL_SAFE_UPDATES = 1;

-- ============================================================
-- GOTOVO. Podaci za login:
--   admin        / Admin123!
--   stamparija1  / Stampar1!
--   stamparija2  / Stampar2!
--   klijent1     / Klijent1!
--   klijent2     / Klijent2!
--   pravno1      / Klijent1!   (pravno lice - za testiranje javnih nabavki)
--   novi_klijent / Klijent1!   (status NA_CEKANJU - ne moze da se uloguje dok admin ne odobri)
-- ============================================================