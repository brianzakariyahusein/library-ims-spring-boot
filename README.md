# Library IMS API

REST API untuk **Library Information Management System (Library IMS)** berbasis Java 21 dan Spring Boot 4.2.1. Aplikasi ini mengelola data master perpustakaan (kategori, buku, anggota, librarian) serta transaksi peminjaman dan pengembalian buku dengan perhitungan denda keterlambatan, dilengkapi autentikasi JWT untuk petugas perpustakaan.

---

## Fitur

- Autentikasi librarian menggunakan **JWT (HS256)** dengan password **BCrypt**.
- Seeding librarian awal melalui environment variable (idempotent, aman dijalankan berulang).
- CRUD **Kategori** (`/api/categories`).
- CRUD **Buku** (`/api/books`) dengan relasi ke kategori dan pengelolaan stok.
- CRUD **Anggota** (`/api/members`).
- Transaksi **Peminjaman** (`/api/loans`): stok buku berkurang otomatis dan peminjaman ditolak jika stok habis.
- Transaksi **Pengembalian** (`/api/returns`): stok buku bertambah kembali dan denda keterlambatan dihitung otomatis Rp1.000/hari.
- Manajemen akun **Librarian** (`/api/librarians`); password dan hash tidak pernah dikembalikan pada respons API.
- Health check publik (`GET /api/health`).
- Validasi request menggunakan Jakarta Bean Validation.
- Penanganan error konsisten dalam format JSON (`400`, `401`, `403`, `404`, `409`).
- Proteksi seluruh endpoint administratif menggunakan Bearer Token.

---

## Teknologi

| Komponen | Keterangan |
|---|---|
| Bahasa | Java 21 |
| Framework | Spring Boot 4.2.1 |
| Security | Spring Security 7.2.1 (OAuth2 Resource Server / JWT) |
| Library JWT | Nimbus JOSE + JWT melalui `spring-boot-starter-security-oauth2-resource-server` |
| Persistensi | Spring Data JPA + Hibernate ORM 7.4.18 |
| Database | MySQL 8.4.3 |
| Build Tool | Apache Maven (Maven Wrapper `./mvnw`) |
| Validasi | Jakarta Bean Validation |
| JSON | Jackson 3 |
| Database Management | Laragon / phpMyAdmin |
| IDE | Visual Studio Code |
| API Testing | Postman |

> Catatan: proyek ini **tidak** memakai JJWT. Spring Boot 4 memakai Jackson 3, sedangkan `jjwt-jackson` masih bergantung pada Jackson 2. Karena itu dipakai encoder/decoder JWT resmi dari Spring Security (Nimbus) yang versinya sudah dikelola oleh BOM Spring Boot 4.2.1.

---

## Prasyarat

- JDK 21
- MySQL 8.4.x (misalnya melalui Laragon)
- Git Bash / terminal (perintah `./mvnw`)
- Postman (untuk pengujian API)

---

## Persiapan Database

Buat database (cukup sekali):

```sql
CREATE DATABASE IF NOT EXISTS library_ims_api_db;
```

Tabel (`categories`, `books`, `members`, `librarians`, `loans`, `returns`) dibuat otomatis oleh Hibernate melalui `spring.jpa.hibernate.ddl-auto=update`. Pengaturan ini hanya untuk development; untuk production gunakan `validate` dan migrasi database.

---

## Konfigurasi Environment

Konfigurasi rahasia tidak disimpan di source code. Aplikasi membaca file `.env` di root proyek melalui baris berikut di `application.properties`:

```properties
spring.config.import=optional:file:.env[.properties]
```

Buat file `.env` di root proyek (sejajar `pom.xml`), lalu isi:

```properties
JWT_SECRET=hasil-openssl-rand-base64-48
INITIAL_LIBRARIAN_EMAIL=admin@library.com
INITIAL_LIBRARIAN_NAME=Administrator
INITIAL_LIBRARIAN_PASSWORD=password123
```

Buat `JWT_SECRET` sekali dengan:

```bash
openssl rand -base64 48
```

| Variabel | Wajib | Default | Keterangan |
|---|---|---|---|
| `DB_URL` | Tidak | `jdbc:mysql://localhost:3306/library_ims_api_db` | URL koneksi MySQL |
| `DB_USERNAME` | Tidak | `root` | Username MySQL |
| `DB_PASSWORD` | Tidak | kosong | Password MySQL |
| `JWT_SECRET` | **Ya** | - | Minimal 32 karakter (byte UTF-8). Aplikasi gagal start jika kosong/terlalu pendek |
| `INITIAL_LIBRARIAN_EMAIL` | Tidak* | - | *Diperlukan saat seeding pertama |
| `INITIAL_LIBRARIAN_NAME` | Tidak | `Library Administrator` | Nama librarian awal |
| `INITIAL_LIBRARIAN_PASSWORD` | Tidak* | - | Minimal 8 karakter; disimpan sebagai hash BCrypt |

Lainnya di `application.properties`:

| Property | Default | Keterangan |
|---|---|---|
| `app.jwt.issuer` | `library-ims-api` | Nilai klaim `iss` pada JWT |
| `app.jwt.expiration-minutes` | `120` | Masa berlaku token (menit) |
| `server.port` | `8080` | Port aplikasi |

**Keamanan file `.env`:**
- `.env` sudah masuk `.gitignore`, jadi tidak akan ikut ter-commit. Jangan pernah menghapus baris tersebut.
- Gunakan `.env.example` sebagai template (tanpa nilai rahasia) yang aman di-commit.
- Jika laptop dipakai bersama, jangan pakai password contoh `password123` untuk data selain testing lokal.

---

## Cara Menjalankan

```bash
# 1. Build + jalankan test
./mvnw clean install

# 2. Jalankan aplikasi
./mvnw spring-boot:run
```

Atau jalankan hasil JAR:

```bash
java -jar target/library-ims-api-0.0.1-SNAPSHOT.jar
```

Cek aplikasi:

```bash
curl http://localhost:8080/api/health
```

```json
{
  "status": "UP",
  "application": "Library IMS API",
  "message": "Application is running successfully"
}
```

Saat start pertama kali, log akan menampilkan:

```
Initial librarian created with email admin@library.com.
```

Start berikutnya akan menampilkan `seeding skipped: librarian with email ... already exists.` karena akun sudah ada.

Jika ingin membuat ulang akun awal dengan password terbaru dari `.env`:

```sql
DELETE FROM librarians WHERE email = 'admin@library.com';
```

lalu restart aplikasi.

---

## Autentikasi

Semua endpoint selain `GET /api/health` dan `POST /api/auth/login` memerlukan header:

```
Authorization: Bearer <JWT_TOKEN>
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@library.com","password":"password123"}'
```

Respons `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

Token berisi klaim `sub` (email), `librarianId`, `name`, `iss`, `iat`, dan `exp`. Token yang salah, kedaluwarsa, atau tidak dikirim akan menghasilkan `401 Unauthorized` dalam format JSON.

Konten JWT ditandatangani HS256 memakai `JWT_SECRET`. Jika secret diganti, semua token lama otomatis tidak valid.

---

## Endpoint

### Authentication

| Method | Endpoint | Akses | Status |
|---|---|---|---|
| POST | `/api/auth/login` | Public | 200, 400, 401 |

### Categories

Base URL: `/api/categories` (semua butuh JWT)

| Method | Endpoint | Deskripsi | Status |
|---|---|---|---|
| POST | `/api/categories` | Tambah kategori | 201, 400, 401 |
| GET | `/api/categories` | Daftar kategori | 200, 401 |
| GET | `/api/categories/{id}` | Detail kategori | 200, 401, 404 |
| PUT | `/api/categories/{id}` | Ubah kategori | 200, 400, 401, 404 |
| DELETE | `/api/categories/{id}` | Hapus kategori | 204, 401, 404, 409 |

### Books

Base URL: `/api/books` (semua butuh JWT)

| Method | Endpoint | Deskripsi | Status |
|---|---|---|---|
| POST | `/api/books` | Tambah buku | 201, 400, 401, 404, 409 |
| GET | `/api/books` | Daftar buku | 200, 401 |
| GET | `/api/books/{id}` | Detail buku | 200, 401, 404 |
| PUT | `/api/books/{id}` | Ubah buku | 200, 400, 401, 404, 409 |
| DELETE | `/api/books/{id}` | Hapus buku | 204, 401, 404, 409 |

### Members

Base URL: `/api/members` (semua butuh JWT)

| Method | Endpoint | Deskripsi | Status |
|---|---|---|---|
| POST | `/api/members` | Tambah anggota | 201, 400, 401, 409 |
| GET | `/api/members` | Daftar anggota | 200, 401 |
| GET | `/api/members/{id}` | Detail anggota | 200, 401, 404 |
| PUT | `/api/members/{id}` | Ubah anggota | 200, 400, 401, 404, 409 |
| DELETE | `/api/members/{id}` | Hapus anggota | 204, 401, 404, 409 |

### Librarians

Base URL: `/api/librarians` (semua butuh JWT)

| Method | Endpoint | Deskripsi | Status |
|---|---|---|---|
| POST | `/api/librarians` | Tambah librarian | 201, 400, 401, 409 |
| GET | `/api/librarians` | Daftar librarian | 200, 401 |
| GET | `/api/librarians/{id}` | Detail librarian | 200, 401, 404 |
| PUT | `/api/librarians/{id}` | Ubah librarian | 200, 400, 401, 404, 409 |
| DELETE | `/api/librarians/{id}` | Hapus librarian | 204, 401, 404, 409 |

Respons librarian **tidak pernah** menyertakan field `password` maupun hash-nya.

### Loans

Base URL: `/api/loans` (semua butuh JWT)

| Method | Endpoint | Deskripsi | Status |
|---|---|---|---|
| POST | `/api/loans` | Catat peminjaman baru | 201, 400, 401, 404, 409 |
| GET | `/api/loans` | Daftar peminjaman | 200, 401 |
| GET | `/api/loans/{id}` | Detail peminjaman | 200, 401, 404 |
| GET | `/api/loans/member/{memberId}` | Daftar peminjaman milik anggota | 200, 401, 404 |

### Returns

Base URL: `/api/returns` (semua butuh JWT)

| Method | Endpoint | Deskripsi | Status |
|---|---|---|---|
| POST | `/api/returns` | Catat pengembalian buku | 201, 400, 401, 404, 409 |
| GET | `/api/returns` | Daftar pengembalian | 200, 401 |
| GET | `/api/returns/{id}` | Detail pengembalian | 200, 401, 404 |

---

## Contoh Request

Semua contoh di bawah memakai header `Authorization: Bearer <token>`.

### Tambah Kategori

```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"categoryName":"Pemrograman","description":"Buku pemrograman dan rekayasa perangkat lunak"}'
```

Respons `201 Created`:

```json
{
  "categoryId": 1,
  "categoryName": "Pemrograman",
  "description": "Buku pemrograman dan rekayasa perangkat lunak"
}
```

### Tambah Buku

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryId": 1,
    "isbn": "978-0132350884",
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "publisher": "Prentice Hall",
    "publicationYear": 2008,
    "stock": 5
  }'
```

Respons `201 Created`:

```json
{
  "bookId": 1,
  "categoryId": 1,
  "categoryName": "Pemrograman",
  "isbn": "978-0132350884",
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "publisher": "Prentice Hall",
  "publicationYear": 2008,
  "stock": 5
}
```

Catatan stok: saat create, `stock` yang tidak dikirim bernilai `0`. Saat update, `stock` yang tidak dikirim berarti stok lama dipertahankan.

### Tambah Member

```bash
curl -X POST http://localhost:8080/api/members \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "memberName": "Budi Santoso",
    "email": "budi@example.com",
    "phone": "08123456789",
    "address": "Jl. Merdeka No. 10",
    "registrationDate": "2026-12-29"
  }'
```

Jika `registrationDate` tidak dikirim, nilainya otomatis tanggal hari ini.

### Tambah Librarian

```bash
curl -X POST http://localhost:8080/api/librarians \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "librarianName": "Siti Aminah",
    "email": "siti@library.com",
    "password": "rahasia123"
  }'
```

Respons `201 Created`:

```json
{
  "librarianId": 2,
  "librarianName": "Siti Aminah",
  "email": "siti@library.com"
}
```

### Ubah Librarian

`PUT /api/librarians/{id}` mewajibkan `librarianName` dan `email`. Field `password` opsional: jika dikirim (8–100 karakter) password akan di-hash ulang; jika tidak dikirim, password lama dipertahankan.

### Tambah Peminjaman

```bash
curl -X POST http://localhost:8080/api/loans \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "memberId": 1,
    "bookId": 1,
    "loanDate": "2026-12-29",
    "dueDate": "2027-01-05"
  }'
```

Respons `201 Created`:

```json
{
  "loanId": 1,
  "memberId": 1,
  "memberName": "Budi Santoso",
  "bookId": 1,
  "bookTitle": "Clean Code",
  "librarianId": 1,
  "librarianName": "Administrator",
  "loanDate": "2026-12-29",
  "dueDate": "2027-01-05",
  "status": "ACTIVE"
}
```

Catatan: `librarianId` diambil dari token JWT. Jika `loanDate` tidak dikirim, nilainya tanggal hari ini; jika `dueDate` tidak dikirim, nilainya `loanDate + 7 hari`. Stok buku berkurang 1 saat peminjaman dibuat; jika stok 0 permintaan ditolak dengan `409`.

### Tambah Pengembalian

```bash
curl -X POST http://localhost:8080/api/returns \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "loanId": 1,
    "returnDate": "2027-01-08",
    "bookCondition": "Good"
  }'
```

Respons `201 Created`:

```json
{
  "returnId": 1,
  "loanId": 1,
  "memberId": 1,
  "memberName": "Budi Santoso",
  "bookId": 1,
  "bookTitle": "Clean Code",
  "returnDate": "2027-01-08",
  "bookCondition": "Good",
  "fine": 3000.00
}
```

Catatan: `returnDate` default hari ini. Denda = jumlah hari keterlambatan × Rp1.000 (`returnDate - dueDate`; 0 jika tidak terlambat). Stok buku bertambah 1 dan status peminjaman menjadi `RETURNED`. Peminjaman yang sudah dikembalikan tidak dapat dikembalikan lagi (`409`).

---

## Aturan Validasi, Konflik, dan Error

| Status | Kapan terjadi |
|---|---|
| `200 OK` | GET/PUT berhasil, login berhasil |
| `201 Created` | POST berhasil |
| `204 No Content` | DELETE berhasil |
| `400 Bad Request` | Validasi body gagal, JSON rusak, tipe parameter path salah, tanggal jatuh tempo sebelum tanggal peminjaman, atau tanggal pengembalian sebelum tanggal peminjaman |
| `401 Unauthorized` | Token tidak ada/tidak valid/kedaluwarsa, atau kredensial login salah |
| `403 Forbidden` | Terautentikasi tetapi tidak berhak mengakses resource |
| `404 Not Found` | ID resource tidak ditemukan, kategori pada buku tidak ditemukan, atau endpoint tidak ada |
| `409 Conflict` | ISBN/email duplikat, atau resource tidak boleh dihapus karena masih direferensikan |
| `500 Internal Server Error` | Kesalahan tak terduga di server |

Aturan bisnis CRUD yang diterapkan:

- `books.isbn`, `members.email`, dan `librarians.email` unik (case-insensitive).
- Email member dan librarian dinormalisasi menjadi huruf kecil.
- Kategori tidak dapat dihapus jika masih ada buku yang memakainya (`409`).
- Buku, member, atau librarian tidak dapat dihapus jika sudah memiliki riwayat peminjaman (`409`).
- Librarian tidak dapat menghapus akunnya sendiri (`409`), dan sistem menolak penghapusan jika hanya tersisa satu librarian (`409`).
- Password librarian minimal 8 karakter dan selalu disimpan sebagai hash BCrypt.
- Peminjaman default 7 hari; stok buku berkurang 1 saat dipinjam dan bertambah 1 saat dikembalikan.
- Peminjaman ditolak (`409`) jika stok buku 0.
- Satu peminjaman hanya dapat dikembalikan sekali (`409`).
- Denda keterlambatan Rp1.000/hari dihitung dari selisih `returnDate - dueDate` (0 jika tidak terlambat).
- Status `OVERDUE` dihitung otomatis pada respons untuk peminjaman `ACTIVE` yang sudah melewati `dueDate` dan belum dikembalikan.

Format error konsisten:

```json
{
  "timestamp": "2026-12-29T13:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Buku tidak ditemukan dengan id: 99",
  "path": "/api/books/99",
  "fieldErrors": {}
}
```

Untuk error validasi, `fieldErrors` berisi nama field dan pesannya:

```json
{
  "timestamp": "2026-12-29T13:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/books",
  "fieldErrors": {
    "title": "Judul wajib diisi",
    "categoryId": "Kategori wajib dipilih"
  }
}
```

---

## Struktur Proyek

```
src/main/java/com/backend/library_ims_api
├── LibraryImsApiApplication.java
├── config
│   ├── InitialLibrarianSeeder.java
│   ├── JwtConfig.java
│   └── SecurityConfig.java
├── controller
│   ├── AuthController.java
│   ├── BookController.java
│   ├── CategoryController.java
│   ├── HealthController.java
│   ├── LibrarianController.java
│   ├── LoanController.java
│   ├── MemberController.java
│   └── ReturnController.java
├── dto
├── entity
│   ├── Book.java
│   ├── Category.java
│   ├── Librarian.java
│   ├── Loan.java
│   ├── LoanStatus.java
│   ├── Member.java
│   └── Return.java
├── exception
│   ├── BadRequestException.java
│   ├── ConflictException.java
│   ├── ErrorResponse.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── repository
├── security
│   ├── JwtService.java
│   ├── RestAccessDeniedHandler.java
│   └── RestAuthenticationEntryPoint.java
└── service
    ├── AuthService.java
    ├── BookService.java
    ├── CategoryService.java
    ├── LibrarianService.java
    ├── LoanService.java
    ├── MemberService.java
    └── ReturnService.java
```

---

## Status Pengembangan

- [x] Phase 1 — Project Setup
- [x] Phase 2 — Database and Entity Design
- [x] Phase 3 — Authentication and Security (BCrypt, JWT, initial librarian)
- [x] Phase 4 — CRUD API (Category, Book, Member, Librarian)
- [x] Phase 5 — Loan and Return (peminjaman, pengembalian, stok, denda keterlambatan Rp1.000/hari)
- [x] Phase 6 — API Testing dengan Postman
- [x] Phase 7 — Dokumentasi dan Laporan

### Pengujian API dengan Postman

Koleksi Postman untuk seluruh endpoint tersedia di `postman/Library-IMS-API.postman_collection.json`. Impor file tersebut ke Postman (atau jalankan lewat Newman) setelah aplikasi berjalan; folder dijalankan berurutan: Health, Auth, Categories, Books, Members, Librarians, Loans, Returns.

```bash
npx newman run postman/Library-IMS-API.postman_collection.json --env-var baseUrl=http://localhost:8080
```

Hasil pengujian terakhir: **45 request, 79 assertion, 0 gagal** (log lengkap di `postman/newman-run.log`).

### Laporan Akhir

Laporan proyek tersedia dalam format Word/PDF di folder `paper/` dan versi Google Docs pada tautan berikut: [Implementation of Library IMS Using Spring Boot - FINAL](https://docs.google.com/document/d/1IxLTMSaCpIt7A9LnrS4g4e6zR1f0j5MK0w8idVyqHmE/edit).

---

## Authors

- **Brian Zakariya** — [GitHub](https://github.com/brianzakariyahusein)
- **Fadlan Adli** —

<!-- Ganti [Nama Rekan] dengan nama rekan proyek sebelum repository dipublikasikan. -->
