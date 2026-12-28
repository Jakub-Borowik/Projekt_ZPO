<div align="center">

# 🏛️ Wirtualne Muzeum

**Interaktywne muzeum 3D w przeglądarce**

Sale, postumenty i eksponaty, które można oglądać z każdej strony i układać po swojemu.

![Java 25](https://img.shields.io/badge/Java-25-E76F00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.7-02303A?style=flat-square&logo=gradle&logoColor=white)
![Status](https://img.shields.io/badge/status-w%20budowie-F5A623?style=flat-square)

</div>

---

> [!NOTE]
> Projekt jest w trakcie tworzenia. Gotowy jest backend, a frontend 3D dopiero powstanie.

## O projekcie

Celem projektu jest aplikacja webowa, w której można zwiedzać wirtualne muzeum i zarządzać jego kolekcją.
Każda sala ma określoną liczbę ponumerowanych postumentów, a na każdym może stanąć jeden eksponat z własnym modelem 3D.

### Co już działa

- **Sale**: dodawanie, edycja i usuwanie, z liczbą postumentów od 1 do 50
- **Eksponaty**: opis, kategoria, rok powstania, autor i miejsce w sali
- **Artyści**: baza autorów przypisywanych do eksponatów
- **Modele 3D**: wgrywanie plików `.glb` i `.gltf` do 50 MB
- **Pilnowanie zasad**: jeden eksponat na postument i brak możliwości usunięcia sali, w której coś stoi
- **Czytelne błędy** w jednolitym formacie JSON
- **Przykładowe dane** dodawane przy pierwszym uruchomieniu

### Plan

- [x] REST API i baza danych
- [x] Wgrywanie modeli 3D
- [x] Testy integracyjne
- [ ] Widok sal i eksponatów w 3D
- [ ] Karta eksponatu z opisem i autorem
- [ ] Panel do zarządzania kolekcją
- [ ] Zrzuty ekranu i wersja demo

## Architektura

```mermaid
flowchart LR
    U["Zwiedzający"] --> F["Frontend 3D<br/>(w planach)"]
    F -- "REST / JSON" --> C
    F -- "modele .glb / .gltf" --> M[("Pliki modeli")]
    subgraph B["Backend: Spring Boot"]
        C["Kontrolery"] --> S["Serwisy<br/>zasady muzeum"] --> R["Repozytoria JPA"]
    end
    R --> D[("PostgreSQL")]
    S --> M
```

### Model danych

```mermaid
erDiagram
    ROOM ||--o{ EXHIBIT : "zawiera"
    ARTIST |o--o{ EXHIBIT : "stworzył"
    ROOM {
        Long id
        String name
        String description
        int slotCount
    }
    EXHIBIT {
        Long id
        String name
        String description
        ExhibitCategory category
        Integer year
        String modelUrl
        int slot
    }
    ARTIST {
        Long id
        String name
        String bio
    }
```

Kategorie eksponatów: rzeźba, malarstwo, historia, antyk, technologia i natura.

## Uruchomienie backendu

### Wymagania

- JDK 25
- baza PostgreSQL

### 1. Pobierz projekt

```bash
git clone https://github.com/Jakub-Borowik/Projekt_ZPO.git
cd Projekt_ZPO/backend
```

### 2. Ustaw połączenie z bazą

Utwórz plik `backend/.env` i wpisz w nim dane swojej bazy:

```properties
DB_URL=jdbc:postgresql://localhost:5432/muzeum
DB_USERNAME=twoj_uzytkownik
DB_PASSWORD=twoje_haslo
```

Tabele utworzą się same przy starcie. Plik `.env` jest w `.gitignore`, więc nie trafi do repozytorium.

### 3. Uruchom

Windows:

```powershell
.\gradlew.bat bootRun
```

Linux i macOS:

```bash
sh gradlew bootRun
```

API będzie dostępne pod adresem `http://localhost:8080`. Na początek otwórz w przeglądarce `http://localhost:8080/api/rooms`.

## API

| Zasób | Metody | Opis |
|---|---|---|
| `/api/rooms` | `GET` `POST` | Lista sal, dodanie sali |
| `/api/rooms/{id}` | `GET` `PUT` `DELETE` | Pojedyncza sala |
| `/api/exhibits` | `GET` `POST` | Lista eksponatów, dodanie eksponatu |
| `/api/exhibits?roomId={id}` | `GET` | Eksponaty z wybranej sali |
| `/api/exhibits/{id}` | `GET` `PUT` `DELETE` | Pojedynczy eksponat |
| `/api/exhibits/categories` | `GET` | Dostępne kategorie |
| `/api/artists` | `GET` `POST` | Lista artystów, dodanie artysty |
| `/api/artists/{id}` | `GET` `PUT` `DELETE` | Pojedynczy artysta |
| `/api/models` | `POST` | Wgranie modelu 3D (pole `file`) |
| `/models/{plik}` | `GET` | Pobranie modelu 3D |

<details>
<summary><b>Przykład: dodanie eksponatu</b></summary>

<br/>

`POST /api/exhibits`

```json
{
  "name": "Amfora grecka",
  "description": "Naczynie na wino",
  "category": "ANTIQUITY",
  "year": -500,
  "modelUrl": null,
  "slot": 0,
  "roomId": 3,
  "artistId": null
}
```

Postumenty są numerowane od 0. Aby dodać model 3D, najpierw wgraj plik przez `/api/models`, a otrzymany adres wpisz w `modelUrl`.

| Kod | Kiedy |
|:-:|---|
| `201` | Eksponat został dodany |
| `400` | Niepoprawne dane, np. brak nazwy |
| `404` | Podana sala lub artysta nie istnieje |
| `409` | Postument jest zajęty albo nie ma go w tej sali |

</details>

## Testy

Testy sprawdzają całe API na tymczasowej bazie PostgreSQL, która uruchamia się sama.

Windows:

```powershell
.\gradlew.bat test
```

Linux i macOS:

```bash
sh gradlew test
```

## Struktura projektu

```text
Projekt_ZPO/
└── backend/
    ├── build.gradle
    └── src/
        ├── main/java/pl/zpo/muzeum/
        │   ├── controller/     Endpointy REST
        │   ├── service/        Logika i zasady muzeum
        │   ├── repository/     Dostęp do bazy danych
        │   ├── model/          Encje: sala, eksponat, artysta
        │   ├── dto/            Dane wejściowe i odpowiedzi API
        │   ├── exception/      Obsługa błędów
        │   └── config/         CORS, pliki modeli, dane startowe
        └── test/               Testy integracyjne
```

## Technologie

| Obszar | Rozwiązanie |
|---|---|
| Backend | Java 25, Spring Boot 4.1 |
| Baza danych | PostgreSQL, Spring Data JPA |
| Testy | JUnit, MockMvc, Embedded Postgres |
| Budowanie | Gradle |
| Frontend | w planach |

---

<div align="center">

**Autor:** [Jakub Borowik](https://github.com/Jakub-Borowik)

</div>
