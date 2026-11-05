# Muzeum 3D – backend (Java + Spring Boot)

Backend aplikacji „Wirtualna galeria 3D”. Udostępnia REST API, z którego korzysta frontend
(React + TypeScript + Three.js). Frontend wyświetla sale z postumentami, a użytkownik
klika myszką eksponat, żeby zobaczyć szczegóły, edytować go albo usunąć.

Ten backend odpowiada za:

- przechowywanie danych o **salach**, **eksponatach** i **artystach** (CRUD),
- pilnowanie reguł biznesowych (np. na jednym postumencie stoi jeden eksponat),
- przyjmowanie plików modeli 3D (`.glb` / `.gltf`) i udostępnianie ich frontendowi.

---

## 1. Technologie

| Co | Po co |
|---|---|
| **Java 25** | Język. Projekt kompiluje się pod Javę 25, więc wymaga JDK 25 lub nowszego. |
| **Spring Boot 3.5** | Framework, który uruchamia serwer HTTP (Tomcat) i łączy wszystkie klasy w całość. |
| **Spring Web** | Kontrolery REST, czyli zamiana żądań HTTP na wywołania metod Javy i wyników na JSON. |
| **Spring Data JPA + Hibernate** | Zapis obiektów Javy do bazy bez pisania SQL. |
| **Bean Validation** | Sprawdzanie danych wejściowych adnotacjami (`@NotBlank`, `@Min`, …). |
| **PostgreSQL (Neon)** | Wspólna baza danych w chmurze, z której korzystają wszystkie laptopy. |
| **Gradle** (wrapper) | Budowanie i uruchamianie projektu (`gradlew`). |
| **JUnit 5 + MockMvc** | Testy całego API. |

---

## 2. Uruchomienie

Wymagane jest tylko **JDK 25 lub nowsze** (sprawdzisz to poleceniem `java -version`).
Gradle nie musi być zainstalowany, bo za pierwszym razem `gradlew` sam go pobierze.

W folderze `backend`:

```bash
# Windows (PowerShell / cmd)
.\gradlew.bat bootRun

# Linux / macOS / Git Bash
./gradlew bootRun
```

Gdy w konsoli pojawi się `Started MuzeumApplication`, serwer działa pod adresem
**http://localhost:8080**.

Szybki test w przeglądarce: http://localhost:8080/api/rooms powinno zwrócić JSON z trzema salami.

Inne przydatne komendy:

```bash
.\gradlew.bat test      # uruchamia testy (raport: build/reports/tests/test/index.html)
.\gradlew.bat build     # kompiluje, testuje i tworzy plik build/libs/muzeum-0.0.1-SNAPSHOT.jar
java -jar build/libs/muzeum-0.0.1-SNAPSHOT.jar   # uruchomienie zbudowanego jara
```

W VS Code (Spring Boot Extension Pack) albo w IntelliJ wystarczy otworzyć folder `backend`
i uruchomić `MuzeumApplication` przyciskiem **Run**.

### Podgląd bazy danych

W panelu Neon otwórz **Tables** albo **SQL Editor**. Zobaczysz tabele `rooms`, `exhibits`, `artists`
i możesz w nich wykonywać zapytania SQL.

> Żeby zacząć od zera, zatrzymaj aplikację i usuń te tabele w panelu Neon. Przy następnym starcie
> powstaną ponownie razem z danymi przykładowymi.

### Wspólna baza na dwóch laptopach

Oba laptopy łączą się z jedną bazą PostgreSQL w chmurze (Neon), więc widzą te same dane:

1. Wpisz adres, użytkownika i hasło do bazy w pliku `backend/.env`.
2. Wyślij `.env` na GitHuba i pobierz go na drugim laptopie. **Repozytorium musi być prywatne**,
   bo plik zawiera hasło do bazy.
3. Uruchom backend z folderu `backend`. Tabele i dane startowe powstaną przy pierwszym starcie.
4. Po wgraniu modelu 3D zrób commit i push folderu `backend/uploads/`, a na drugim laptopie pull.
   Do tego czasu drugi laptop zobaczy eksponat, ale nie załaduje jego modelu.

Backend nie wystartuje bez internetu ani bez poprawnych danych w `.env`. Testy działają na
tymczasowym PostgreSQL uruchamianym lokalnie, więc nie zmieniają danych we wspólnej bazie.

---

## 3. Struktura projektu

Układ jest taki jak w projektach z zajęć: jeden pakiet główny i podpakiety według warstw.

```
backend/
├── build.gradle                 ← zależności i pluginy (odpowiednik pom.xml z Mavena)
├── settings.gradle              ← nazwa projektu
├── gradlew, gradlew.bat         ← Gradle wrapper (uruchamianie bez instalowania Gradle)
├── gradle/wrapper/              ← pliki wrappera (wersja Gradle)
├── .env                         ← adres i hasło do bazy w chmurze
├── uploads/                     ← (tworzy się sam, idzie na GitHuba) wgrane modele 3D
└── src/
    ├── main/
    │   ├── java/pl/zpo/muzeum/
    │   │   ├── MuzeumApplication.java   ← klasa z main(), start aplikacji
    │   │   ├── config/                  ← konfiguracja (CORS, pliki, dane startowe)
    │   │   │   ├── WebConfig.java
    │   │   │   └── DataInitializer.java
    │   │   ├── controller/              ← REST API: adresy URL → metody
    │   │   │   ├── RoomController.java
    │   │   │   ├── ExhibitController.java
    │   │   │   ├── ArtistController.java
    │   │   │   └── ModelFileController.java
    │   │   ├── dto/                     ← obiekty wejścia/wyjścia API (JSON)
    │   │   │   ├── RoomRequest / RoomResponse
    │   │   │   ├── ExhibitRequest / ExhibitResponse
    │   │   │   ├── ArtistRequest / ArtistResponse
    │   │   │   └── ModelUploadResponse
    │   │   ├── exception/               ← własne wyjątki + zamiana ich na odpowiedzi HTTP
    │   │   │   ├── NotFoundException.java
    │   │   │   ├── BusinessRuleException.java
    │   │   │   ├── ErrorResponse.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── model/                   ← encje, czyli klasy = tabele w bazie
    │   │   │   ├── BaseEntity.java
    │   │   │   ├── Room.java
    │   │   │   ├── Exhibit.java
    │   │   │   ├── ExhibitCategory.java (enum)
    │   │   │   └── Artist.java
    │   │   ├── repository/              ← dostęp do bazy (Spring Data)
    │   │   │   ├── RoomRepository.java
    │   │   │   ├── ExhibitRepository.java
    │   │   │   └── ArtistRepository.java
    │   │   └── service/                 ← logika biznesowa
    │   │       ├── RoomService.java
    │   │       ├── ExhibitService.java
    │   │       ├── ArtistService.java
    │   │       └── ModelStorageService.java
    │   └── resources/
    │       └── application.properties  ← ustawienia (port, baza, upload, CORS)
    └── test/java/pl/zpo/muzeum/
        └── ApiIntegrationTest.java      ← testy całego API
```

W porównaniu z monolitem z poprzedniego semestru nie ma tu pakietu `views`, bo widoki
robi osobno frontend w React. Doszły za to `dto` i `exception`, czyli typowe elementy
backendu, który wystawia samo API.

---

## 4. Jak to działa – droga jednego żądania

Przykład: frontend wysyła `POST /api/exhibits`, żeby dodać nowy eksponat.

```
 Frontend (React)
      │  POST /api/exhibits   { "name": "Waza", "slot": 2, "roomId": 1, ... }
      ▼
┌──────────────────────┐
│ ExhibitController    │  1. Spring zamienia JSON na obiekt ExhibitRequest
│  (controller)        │  2. @Valid sprawdza adnotacje (np. name nie może być puste)
└─────────┬────────────┘     → jeśli źle: GlobalExceptionHandler zwraca 400
          │ exhibitService.create(request)
          ▼
┌──────────────────────┐
│ ExhibitService       │  3. pobiera salę (RoomService) i artystę (ArtistService)
│  (service)           │     → brak sali: NotFoundException → 404
│                      │  4. sprawdza reguły: numer postumentu mieści się w sali,
│                      │     postument jest wolny → inaczej BusinessRuleException → 409
│                      │  5. tworzy obiekt Exhibit (encja)
└─────────┬────────────┘
          │ exhibitRepository.save(exhibit)
          ▼
┌──────────────────────┐
│ ExhibitRepository    │  6. Hibernate generuje INSERT INTO exhibits ...
│  (repository)        │
└─────────┬────────────┘
          ▼
      PostgreSQL
          │
          ▼  (powrót)
   Exhibit → ExhibitResponse.from(...) → JSON → 201 Created → Frontend
```

**Zasada: każda warstwa rozmawia tylko z warstwą bezpośrednio pod nią.**

- **Kontroler** nie zawiera logiki. Odbiera żądanie, wywołuje serwis i zwraca wynik.
- **Serwis** zawiera całą logikę („czy wolno to zrobić?”) i jako jedyny używa repozytoriów.
- **Repozytorium** tylko czyta i zapisuje dane w bazie.
- **Encje (model)** opisują tabele. Nie wychodzą poza serwis, bo na zewnątrz idą DTO.

### Dlaczego są osobne DTO, skoro są encje?

- `ExhibitRequest` zawiera tylko to, co frontend może ustawić. Nie ma w nim `id`, a salę
  i artystę podaje się jako `roomId` / `artistId`.
- `ExhibitResponse` zawiera to, czego frontend potrzebuje do wyświetlenia, np. gotowe
  `roomName` i `artistName`, więc nie trzeba wysyłać kolejnych zapytań.
- Encja może się zmieniać (nowe kolumny, relacje), a format API pozostaje stabilny.
- DTO to rekordy Javy (`record`), czyli niemutowalne klasy z gotowymi getterami i konstruktorem.

### Wstrzykiwanie zależności (Dependency Injection)

Żadna klasa nie robi `new RoomService(...)`. Spring przy starcie:

1. znajduje klasy z adnotacjami `@RestController`, `@Service`, `@Component`, `@Configuration`
   oraz interfejsy repozytoriów,
2. tworzy z nich obiekty (beany),
3. przekazuje je do konstruktorów klas, które ich potrzebują.

Dlatego np. `ExhibitService` ma konstruktor z parametrami `ExhibitRepository`, `RoomService`
i `ArtistService`, a Spring sam je tam podaje.

### Transakcje

Serwisy mają adnotację `@Transactional`, więc każda metoda wykonuje się w jednej transakcji
bazodanowej. Jeśli w środku poleci wyjątek, wszystkie zmiany zostaną wycofane. Dzięki temu
w metodach `update` nie trzeba wołać `save()`: Hibernate sam zapisuje zmiany w encji
pobranej w tej samej transakcji (tzw. *dirty checking*). Metody tylko do odczytu mają
`@Transactional(readOnly = true)`.

---

## 5. Model danych

```
┌──────────────┐ 1        * ┌────────────────────┐ *        0..1 ┌─────────────┐
│ Room (sala)  │────────────│ Exhibit (eksponat) │────────────────│ Artist      │
├──────────────┤            ├────────────────────┤                ├─────────────┤
│ id           │            │ id                 │                │ id          │
│ name (unik.) │            │ name               │                │ name        │
│ description  │            │ description        │                │ bio         │
│ slotCount    │            │ category (enum)    │                └─────────────┘
└──────────────┘            │ year               │
                            │ modelUrl           │
                            │ slot               │
                            │ room_id  (FK)      │
                            │ artist_id (FK)     │
                            └────────────────────┘
```

- **Room**: sala z określoną liczbą postumentów (`slotCount`). Frontend rysuje tyle
  postumentów w scenie 3D i ustawia na nich modele.
- **Exhibit**: eksponat stojący na postumencie `slot` (numery od `0` do `slotCount - 1`)
  w sali `room`. W bazie para (`room_id`, `slot`) jest unikalna.
- **Artist**: twórca. Przypisanie do eksponatu jest opcjonalne.
- **ExhibitCategory**: enum `SCULPTURE, PAINTING, HISTORY, ANTIQUITY, TECHNOLOGY, NATURE`.
- **BaseEntity**: abstrakcyjna klasa bazowa z polem `id`, po której dziedziczą wszystkie
  encje (`@MappedSuperclass`). To dobry przykład dziedziczenia do pokazania na zajęciach.

Tabele tworzy Hibernate na podstawie tych klas (`spring.jpa.hibernate.ddl-auto=update`),
więc nie trzeba pisać SQL.

### Reguły biznesowe (w serwisach)

| Reguła | Gdzie | Kod HTTP przy naruszeniu |
|---|---|---|
| Nazwa sali jest unikalna (bez rozróżniania wielkości liter) | `RoomService.create/update` | 409 |
| Nie można zmniejszyć sali, jeśli dalsze postumenty są zajęte | `RoomService.update` | 409 |
| Nie można usunąć sali, w której są eksponaty | `RoomService.delete` | 409 |
| `slot` musi mieścić się w liczbie postumentów sali | `ExhibitService.checkSlot` | 409 |
| Na jednym postumencie stoi jeden eksponat | `ExhibitService.create/update` | 409 |
| Nie można usunąć artysty, który ma eksponaty | `ArtistService.delete` | 409 |

---

## 6. API – lista endpointów

Wszystkie odpowiedzi są w formacie JSON. Bazowy adres: `http://localhost:8080`.

### Sale – `/api/rooms`

| Metoda | Adres | Opis | Odpowiedź |
|---|---|---|---|
| GET | `/api/rooms` | lista sal | 200 |
| GET | `/api/rooms/{id}` | jedna sala | 200 / 404 |
| POST | `/api/rooms` | nowa sala | 201 / 400 / 409 |
| PUT | `/api/rooms/{id}` | edycja sali | 200 / 400 / 404 / 409 |
| DELETE | `/api/rooms/{id}` | usunięcie sali | 204 / 404 / 409 |

Ciało POST/PUT:
```json
{ "name": "Sala D – Malarstwo", "description": "Obrazy olejne", "slotCount": 8 }
```
Odpowiedź (zawiera też liczbę eksponatów):
```json
{ "id": 4, "name": "Sala D – Malarstwo", "description": "Obrazy olejne", "slotCount": 8, "exhibitCount": 0 }
```

### Eksponaty – `/api/exhibits`

| Metoda | Adres | Opis | Odpowiedź |
|---|---|---|---|
| GET | `/api/exhibits` | wszystkie eksponaty | 200 |
| GET | `/api/exhibits?roomId=1` | eksponaty z jednej sali (posortowane po `slot`) | 200 / 404 |
| GET | `/api/exhibits/{id}` | jeden eksponat | 200 / 404 |
| GET | `/api/exhibits/categories` | lista kategorii (do selecta) | 200 |
| POST | `/api/exhibits` | nowy eksponat | 201 / 400 / 404 / 409 |
| PUT | `/api/exhibits/{id}` | edycja lub przeniesienie eksponatu | 200 / 400 / 404 / 409 |
| DELETE | `/api/exhibits/{id}` | usunięcie | 204 / 404 |

Ciało POST/PUT:
```json
{
  "name": "Waza grecka",
  "description": "Amfora z VI w. p.n.e.",
  "category": "ANTIQUITY",
  "year": -550,
  "modelUrl": "/models/3f2c...e1.glb",
  "slot": 0,
  "roomId": 3,
  "artistId": null
}
```
Odpowiedź:
```json
{
  "id": 4, "name": "Waza grecka", "description": "Amfora z VI w. p.n.e.",
  "category": "ANTIQUITY", "year": -550, "modelUrl": "/models/3f2c...e1.glb",
  "slot": 0, "roomId": 3, "roomName": "Sala C – Antyk",
  "artistId": null, "artistName": null
}
```

### Artyści – `/api/artists`

Te same operacje co dla sal: `GET /api/artists`, `GET /api/artists/{id}`, `POST`, `PUT /{id}`,
`DELETE /{id}`. Ciało: `{ "name": "Jan Kowalski", "bio": "..." }`.

### Modele 3D – `/api/models` i `/models/**`

| Metoda | Adres | Opis |
|---|---|---|
| POST | `/api/models` | upload pliku (`multipart/form-data`, pole `file`, tylko `.glb`/`.gltf`, maks. 50 MB) |
| GET | `/models/{nazwa}` | pobranie wgranego pliku (tego adresu używa Three.js) |

Odpowiedź uploadu:
```json
{ "url": "/models/3f2c9a1e-....glb", "originalName": "waza.glb", "size": 1834221 }
```

**Typowy przepływ we frontendzie przy dodawaniu eksponatu:**

1. użytkownik wybiera plik `.glb` → `POST /api/models` → dostajemy `url`,
2. wysyłamy `POST /api/exhibits` z `modelUrl` równym temu `url`,
3. scena 3D ładuje model przez `useGLTF("http://localhost:8080" + modelUrl)`.

Pliki trafiają do folderu `backend/uploads/` pod losową nazwą (UUID), więc nie ma kolizji
ani problemów z polskimi znakami. `modelUrl` może też być pełnym adresem z internetu.

### Format błędów

Każdy błąd ma ten sam kształt (`GlobalExceptionHandler`):

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Postument 2 w tej sali jest zajęty",
  "fieldErrors": {},
  "timestamp": "2026-11-04T13:10:00Z"
}
```
Przy błędach walidacji (400) `fieldErrors` mówi, które pole jest złe, np.
`{ "name": "must not be blank" }`. Frontend może pokazać ten komunikat przy polu formularza.

---

## 7. Konfiguracja – `application.properties`

| Klucz | Wartość | Znaczenie |
|---|---|---|
| `server.port` | `8080` | port serwera |
| `spring.datasource.url` | `DB_URL` z pliku `.env` | adres bazy. `DB_USERNAME` i `DB_PASSWORD` podaje się tak samo |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate tworzy i aktualizuje tabele |
| `app.models.dir` | `uploads` | folder na modele 3D |
| `spring.servlet.multipart.max-file-size` | `50MB` | maksymalny rozmiar uploadu |
| `app.cors.allowed-origins` | `http://localhost:5173` | adres frontendu (Vite), któremu wolno wołać API. Kilka adresów oddziela się przecinkiem |

**CORS:** frontend na porcie 5173 i backend na porcie 8080 to dla przeglądarki dwie różne
„strony”. Bez wpisu w `WebConfig.addCorsMappings` przeglądarka zablokowałaby zapytania.

---

## 8. Dane startowe

`DataInitializer` implementuje `CommandLineRunner`, więc Spring wywołuje go raz po starcie.
Jeśli baza jest pusta, dodaje:

- 3 sale: *Sala A – Rzeźba* (6 postumentów), *Sala B – Historia* (4), *Sala C – Antyk* (5),
- 2 artystów,
- 3 eksponaty bez modeli (`modelUrl = null`). Frontend może wtedy pokazać zastępczą bryłę.

---

## 9. Testy

`ApiIntegrationTest` uruchamia całą aplikację z tymczasowym PostgreSQL i wysyła żądania przez
`MockMvc`. Sprawdza:

- czy lista sal zwraca dane startowe,
- dodanie eksponatu (201) i odrzucenie zajętego postumentu (409),
- odrzucenie postumentu spoza sali (409),
- błąd walidacji z polami (400),
- brak eksponatu (404),
- blokadę usunięcia sali z eksponatami (409),
- upload pliku `.glb` (201) i odrzucenie innego typu (400).

Każdy test ma `@Transactional`, więc po nim zmiany w bazie są cofane i testy sobie nie przeszkadzają.

```bash
.\gradlew.bat test
```

---

## 10. Testowanie API ręcznie

Bez frontendu można użyć przeglądarki (zapytania GET), Postmana, rozszerzenia REST Client
w VS Code albo `curl` (w PowerShell `curl.exe`):

```bash
curl.exe http://localhost:8080/api/rooms
curl.exe "http://localhost:8080/api/exhibits?roomId=1"

curl.exe -X POST http://localhost:8080/api/exhibits -H "Content-Type: application/json" ^
  -d "{\"name\":\"Waza\",\"category\":\"ANTIQUITY\",\"slot\":0,\"roomId\":3}"

curl.exe -X POST http://localhost:8080/api/models -F "file=@C:\sciezka\do\modelu.glb"
```

---

## 11. Co można dodać później (pomysły na rozbudowę)

- **Spring Security**: logowanie administratora; tylko on mógłby edytować, a goście tylko oglądać.
- **Paginacja i wyszukiwanie** (`Pageable`, `findByNameContainingIgnoreCase`).
- **Dziedziczenie encji**, np. `Painting` i `Sculpture` jako podklasy `Exhibit` z `@Inheritance`.
  To dobry temat na pokazanie OOP.
- **Dokumentacja API**: zależność `springdoc-openapi` daje Swagger UI pod `/swagger-ui.html`.