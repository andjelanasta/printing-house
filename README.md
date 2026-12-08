# 🖨️ Printing House

A full-stack web platform that connects **clients** with **printing houses**. Clients browse and order printing products (business cards, flyers, banners, printed mugs and T-shirts). Companies and institutions can also open **public procurements**, where printing houses compete with sealed bids and the lowest bid wins automatically.

Project for the course **Internet Application Programming (PIA)** at the School of Electrical Engineering, University of Belgrade.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | Angular 20 (standalone components, route guards), TypeScript |
| Backend | Spring Boot 3.5, REST API, Java |
| Database | MySQL, accessed with JDBC through a DAO layer (repository interfaces and implementations) |
| Security | BCrypt password hashing (Spring Security Crypto), role-based route guards |
| Other | Spring Mail (password reset emails), OpenPDF (invoice PDFs), Leaflet + OpenStreetMap, Nominatim geocoding |

## User roles and features

### 👤 Guest
- Home page with the most-liked products and the printing houses with the largest catalogues
- **Product search** by text, category, subcategory and price range, with sorting
- Product details with images, colours, likes and dislikes, and comments
- **Registration** as an individual or as a legal entity (company name, tax ID, registration number, profile picture upload)
- **Password reset by email**: a one-time token link with an expiry time

### 🛒 Client (individual or legal entity)
- **Shopping cart** with products from several printing houses: the order is split into a separate invoice for each printing house
- Order history with status tracking
- **Invoice download as PDF**, generated on the server with OpenPDF
- Like or dislike products (one vote per client) and leave comments
- Profile editing and profile picture upload

### 🏛️ Legal entity: public procurement
- Create a **public procurement**: a list of items with quantities and a closing date
- Printing houses submit **sealed bids** with a price for each item
- When the procurement closes, the **lowest bid wins automatically**: the procurement is closed, the winner is recorded, and an **invoice is generated** from the winning bid prices

### 🖨️ Printing house
- Product management: add, edit and delete products with images, stock, prices and colours
- **Bulk import of products from a JSON file**
- Location shown on an **interactive Leaflet map**; the address is converted to coordinates with the **Nominatim geocoding API**
- Manage incoming orders and change their status
- Browse open procurements and submit bids

### 🛠️ Administrator
- **Approve or reject** new registrations (accounts wait for approval)
- Manage all users
- Manage categories and subcategories
- **Statistics dashboard**: user counts by type, number of products and orders, total revenue, and orders by status

## Architecture

```
┌──────────────────────┐   HTTP / JSON    ┌─────────────────────────┐   JDBC   ┌─────────┐
│  Angular 20 (4200)   │ ───────────────▶ │  Spring Boot REST (8080)│ ───────▶ │  MySQL  │
│  components,         │                  │  controllers → DAO repos│          └─────────┘
│  services, guards    │                  │  mail · PDF · geocoding │──▶ Nominatim API
└──────────────────────┘                  └─────────────────────────┘
```

**Backend** (`backend/src/main/java/com/example/backend`)
- `controllers/`: REST endpoints for users, products, categories, orders and invoices, procurements, ratings, comments, statistics and password reset
- `db/dao/`: repository interfaces (`IProizvodRepo` …) and their JDBC implementations with prepared statements
- `models/`, `models/dto/`: domain models and data transfer objects
- `util/`: `PdfService`, `MailService`, `GeocodingService`, `LicitacijaService` (procurement closing), `PasswordUtil` (BCrypt), `ValidationUtil`, `FileUploadUtil`

**Frontend** (`frontend/src/app`)
- One component per page: `pocetna` (home), `pretraga` (search), `detalji-proizvoda` (product details), `korpa` (cart), `klijent`, `stampar` (printing house), `admin`, `moje-nabavke` (my procurements) …
- `services/`: one service per backend resource
- `auth-guard.ts`: role-based route protection (`ADMIN`, `STAMPAR`, `KLIJENT_FIZICKO`, `KLIJENT_PRAVNO`)

## Database

The full schema and test data are in [`database/printing_house.sql`](database/printing_house.sql). Main tables:

| Area | Tables |
|---|---|
| Users | `korisnik` (four user types, approval status, location), `password_reset_token` |
| Catalogue | `kategorija`, `potkategorija`, `proizvod`, `proizvod_dodatna_slika`, `proizvod_boja`, `usluga_stampe` |
| Feedback | `ocena_proizvoda` (one like or dislike per client per product), `komentar` |
| Orders | `faktura`, `stavka_fakture` |
| Procurement | `javna_nabavka`, `stavka_nabavke`, `ponuda` (one bid per printing house per procurement), `stavka_ponude` |

Integrity rules are enforced in the schema with foreign keys, `ON DELETE CASCADE` where dependent data should go too, `UNIQUE` constraints, and `ENUM` statuses.

## Getting started

### Prerequisites
- Node.js 20+ and npm
- Java (the version set in `backend/pom.xml`)
- MySQL 8

### 1. Database
```bash
mysql -u root -p < database/printing_house.sql
```

### 2. Backend
The database connection uses `localhost:3306/printing_house` with user `root` and no password by default. You can change this with environment variables:

```bash
export DB_URL=jdbc:mysql://localhost:3306/printing_house
export DB_USERNAME=root
export DB_PASSWORD=your_password

# optional: SMTP credentials for password reset emails (e.g. a Mailtrap sandbox)
export MAIL_USERNAME=...
export MAIL_PASSWORD=...

cd backend
./mvnw spring-boot:run
```
The API runs on http://localhost:8080.

### 3. Frontend
```bash
cd frontend
npm install
npm start
```
Open http://localhost:4200.

### Demo accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `Admin123!` |
| Printing house | `stamparija1` | `Stampar1!` |
| Client (individual) | `klijent1` | `Klijent1!` |
| Client (legal entity) | `pravno1` | `Klijent1!` |
| Waiting for approval | `novi_klijent` | `Klijent1!` |

The administrator logs in through `/admin-login`.

## Author

**Anđela Nastasijević:** [GitHub](https://github.com/andjelanasta)
