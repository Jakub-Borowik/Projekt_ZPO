# Opis klas i metod backendu

Ten plik wyjaśnia po kolei każdą klasę backendu i każdą metodę, która jest w niej napisana,
a na końcu tłumaczy, jak działa baza danych. Opis API i uruchamianie są w [README.md](README.md).

**Spis treści**

1. [Jak czytać ten projekt](#1-jak-czytać-ten-projekt)
2. [Klasa startowa](#2-klasa-startowa)
3. [Encje – pakiet `model`](#3-encje--pakiet-model)
4. [Repozytoria – pakiet `repository`](#4-repozytoria--pakiet-repository)
5. [DTO – pakiet `dto`](#5-dto--pakiet-dto)
6. [Serwisy – pakiet `service`](#6-serwisy--pakiet-service)
7. [Kontrolery – pakiet `controller`](#7-kontrolery--pakiet-controller)
8. [Wyjątki – pakiet `exception`](#8-wyjątki--pakiet-exception)
9. [Konfiguracja – pakiet `config`](#9-konfiguracja--pakiet-config)
10. [Testy](#10-testy)
11. [Baza danych](#11-baza-danych)

---

## 1. Jak czytać ten projekt

Żądanie HTTP przechodzi przez warstwy zawsze w tej samej kolejności:

```
Frontend → Kontroler → Serwis → Repozytorium → PostgreSQL
             (DTO)     (encje)     (encje)
```

| Warstwa | Pytanie, na które odpowiada |
|---|---|
| **Kontroler** | Jaki adres URL wywołuje jaką metodę? |
| **Serwis** | Czy wolno to zrobić i co dokładnie trzeba zrobić? |
| **Repozytorium** | Jak odczytać lub zapisać dane w bazie? |
| **Encja** | Jak wygląda tabela w bazie? |
| **DTO** | Jak wygląda JSON wysyłany i odbierany przez API? |

Adnotacje, które powtarzają się w całym kodzie:

| Adnotacja | Znaczenie |
|---|---|
| `@RestController` | Klasa obsługuje żądania HTTP, a to, co metoda zwróci, staje się JSON-em. |
| `@Service`, `@Component`, `@Configuration` | Spring tworzy obiekt tej klasy i podaje go innym klasom przez konstruktor. |
| `@Entity` | Klasa odpowiada tabeli w bazie. |
| `@Transactional` | Metoda działa w jednej transakcji. Gdy poleci wyjątek, zmiany są wycofywane. |
| `@Valid` | Spring sprawdza adnotacje walidacyjne obiektu, zanim wywoła metodę. |

---

## 2. Klasa startowa

### `MuzeumApplication`

Punkt wejścia programu. `@SpringBootApplication` każe Springowi przeszukać ten pakiet i wszystkie
podpakiety, a potem utworzyć obiekty znalezionych klas.

| Metoda | Co robi |
|---|---|
| `main(String[] args)` | Uruchamia Springa: tworzy obiekty, łączy się z bazą i startuje serwer na porcie 8080. |

---

## 3. Encje – pakiet `model`

Encja to klasa Javy, której obiekty są zapisywane jako wiersze tabeli. Tabele tworzy na ich
podstawie Hibernate.

Każda encja ma pusty konstruktor `protected`. Nie używa go nasz kod, tylko Hibernate, który
potrzebuje go, żeby utworzyć obiekt przy odczycie z bazy.

### `BaseEntity` (klasa abstrakcyjna)

Wspólna klasa bazowa encji. `@MappedSuperclass` oznacza, że nie ma własnej tabeli, a jej pole
trafia do tabel klas pochodnych.

| Element | Opis |
|---|---|
| pole `id` | Klucz główny, nadawany przez bazę (`GenerationType.IDENTITY`). |
| `getId()` | Zwraca `id`. Nie ma settera, bo identyfikator ustawia baza. |

### `Room` – sala (tabela `rooms`)

Pola: `name` (unikalna, maks. 100 znaków), `description` (maks. 1000), `slotCount` (liczba postumentów).

| Metoda | Co robi |
|---|---|
| `Room(name, description, slotCount)` | Tworzy nową salę. |
| `getName()` / `setName(...)` | Odczyt i zmiana nazwy. |
| `getDescription()` / `setDescription(...)` | Odczyt i zmiana opisu. |
| `getSlotCount()` / `setSlotCount(...)` | Odczyt i zmiana liczby postumentów. |

### `Exhibit` – eksponat (tabela `exhibits`)

Para kolumn (`room_id`, `slot`) jest unikalna, więc nawet sama baza nie pozwoli postawić dwóch
eksponatów na jednym postumencie.

| Pole | Opis |
|---|---|
| `name`, `description` | Nazwa (maks. 150 znaków) i opis (maks. 2000). |
| `category` | Wartość enuma, zapisywana w bazie jako tekst (`@Enumerated(EnumType.STRING)`). |
| `year` | Rok powstania, może być pusty. Kolumna nazywa się `creation_year`, bo `year` to słowo kluczowe SQL. |
| `modelUrl` | Adres pliku 3D, może być pusty. |
| `slot` | Numer postumentu, od 0 do `slotCount - 1`. |
| `room` | Sala, wymagana. `@ManyToOne`: wiele eksponatów może należeć do jednej sali. |
| `artist` | Artysta, opcjonalny. Również `@ManyToOne`. |

| Metoda | Co robi |
|---|---|
| `Exhibit(name, description, category, year, modelUrl, slot, room, artist)` | Tworzy nowy eksponat. |
| `getName()` / `setName(...)` | Odczyt i zmiana nazwy. |
| `getDescription()` / `setDescription(...)` | Odczyt i zmiana opisu. |
| `getCategory()` / `setCategory(...)` | Odczyt i zmiana kategorii. |
| `getYear()` / `setYear(...)` | Odczyt i zmiana roku. |
| `getModelUrl()` / `setModelUrl(...)` | Odczyt i zmiana adresu modelu. |
| `getSlot()` / `setSlot(...)` | Odczyt i zmiana postumentu. |
| `getRoom()` / `setRoom(...)` | Odczyt i zmiana sali. |
| `getArtist()` / `setArtist(...)` | Odczyt i zmiana artysty. |

### `Artist` – artysta (tabela `artists`)

Pola: `name` (maks. 100 znaków), `bio` (maks. 2000).

| Metoda | Co robi |
|---|---|
| `Artist(name, bio)` | Tworzy nowego artystę. |
| `getName()` / `setName(...)` | Odczyt i zmiana nazwy. |
| `getBio()` / `setBio(...)` | Odczyt i zmiana biografii. |

### `ExhibitCategory` (enum)

Stała lista kategorii: `SCULPTURE`, `PAINTING`, `HISTORY`, `ANTIQUITY`, `TECHNOLOGY`, `NATURE`.
Nie ma własnych metod. Metodę `values()`, której używa `ExhibitController`, Java dodaje do każdego enuma sama.

---

## 4. Repozytoria – pakiet `repository`

Repozytoria to same interfejsy, bez implementacji. Tworzy ją Spring Data podczas startu aplikacji,
**a zapytanie SQL wynika z nazwy metody**, np. `countByRoomId` oznacza
`SELECT COUNT(*) ... WHERE room_id = ?`.

Każde repozytorium dziedziczy po `JpaRepository`, więc ma gotowe metody. W tym projekcie używane są
`findAll()`, `findById(id)`, `save(obiekt)`, `delete(obiekt)` i `count()`.

### `RoomRepository`

| Metoda | Co robi |
|---|---|
| `existsByNameIgnoreCase(name)` | Sprawdza, czy istnieje sala o tej nazwie, bez względu na wielkość liter. |

### `ExhibitRepository`

| Metoda | Co robi |
|---|---|
| `findByRoomIdOrderBySlotAsc(roomId)` | Zwraca eksponaty z sali, posortowane rosnąco po postumencie. |
| `existsByRoomIdAndSlot(roomId, slot)` | Sprawdza, czy dany postument w sali jest zajęty. |
| `existsByRoomIdAndSlotGreaterThanEqual(roomId, slot)` | Sprawdza, czy coś stoi na postumencie o numerze `slot` lub wyższym. Przydaje się przy zmniejszaniu sali. |
| `countByRoomId(roomId)` | Liczy eksponaty w sali. |
| `countByArtistId(artistId)` | Liczy eksponaty danego artysty. |

### `ArtistRepository`

Nie ma własnych metod, wystarczają te odziedziczone z `JpaRepository`.

---

## 5. DTO – pakiet `dto`

DTO to obiekty opisujące JSON w API. Są **rekordami** (`record`), więc Java sama tworzy dla nich
konstruktor, metody do odczytu pól (np. `name()`, a nie `getName()`) oraz `equals`, `hashCode`
i `toString`.

- Klasy `...Request` opisują to, co przysyła frontend, i mają adnotacje walidacyjne.
- Klasy `...Response` opisują to, co odsyła backend.

### Dane wejściowe

Te rekordy nie mają własnych metod, a tylko pola z regułami:

| Rekord | Pola i reguły |
|---|---|
| `RoomRequest` | `name` (wymagana, maks. 100), `description` (maks. 1000), `slotCount` (od 1 do 50). |
| `ExhibitRequest` | `name` (wymagana, maks. 150), `description` (maks. 2000), `category` (wymagana), `year`, `modelUrl` (maks. 500), `slot` (wymagany, co najmniej 0), `roomId` (wymagane), `artistId`. |
| `ArtistRequest` | `name` (wymagana, maks. 100), `bio` (maks. 2000). |

Pole `slot` ma typ `Integer`, a nie `int`. Gdyby frontend go nie wysłał, `int` przyjąłby po cichu
wartość 0, a `Integer` przyjmuje `null`, który `@NotNull` odrzuca błędem 400.

### Dane wyjściowe

Metoda statyczna `from(...)` zamienia encję na DTO:

| Rekord | Metoda | Co robi |
|---|---|---|
| `RoomResponse` | `from(room, exhibitCount)` | Kopiuje dane sali i dodaje liczbę eksponatów, której nie ma w encji. |
| `ExhibitResponse` | `from(exhibit)` | Kopiuje dane eksponatu i dodaje `roomName` oraz `artistName`. Gdy artysty nie ma, `artistId` i `artistName` to `null`. |
| `ArtistResponse` | `from(artist)` | Kopiuje `id`, `name` i `bio`. |
| `ModelUploadResponse` | brak | Zawiera `url`, `originalName` i `size` wgranego pliku. Tworzy go `ModelStorageService`. |

---

## 6. Serwisy – pakiet `service`

Tu jest cała logika aplikacji. Kontrolery wywołują serwisy, a serwisy korzystają z repozytoriów.

Klasy `RoomService`, `ExhibitService` i `ArtistService` mają `@Transactional`, a metody tylko do
odczytu `@Transactional(readOnly = true)`. W metodach `update` nie ma wywołania `save()`, bo Hibernate
sam zapisuje zmiany w encji pobranej w tej samej transakcji (to tzw. *dirty checking*).

### `RoomService`

| Metoda | Co robi |
|---|---|
| `RoomService(roomRepository, exhibitRepository)` | Konstruktor, Spring podaje tu repozytoria. |
| `findAll()` | Zwraca wszystkie sale jako `RoomResponse`. |
| `findById(id)` | Zwraca jedną salę albo błąd 404. |
| `create(request)` | Tworzy salę. Gdy nazwa jest już zajęta, zwraca 409. |
| `update(id, request)` | Zmienia salę. Zwraca 409, gdy nowa nazwa jest zajęta albo gdy zmniejszenie sali objęłoby zajęte postumenty. |
| `delete(id)` | Usuwa salę. Gdy są w niej eksponaty, zwraca 409. |
| `getRoom(id)` | Zwraca encję `Room` albo rzuca `NotFoundException`. Korzysta z niej też `ExhibitService`. |
| `toResponse(room)` (prywatna) | Liczy eksponaty w sali i tworzy `RoomResponse`. |

### `ExhibitService`

| Metoda | Co robi |
|---|---|
| `ExhibitService(exhibitRepository, roomService, artistService)` | Konstruktor. |
| `findAll(roomId)` | Bez `roomId` zwraca wszystkie eksponaty. Z `roomId` zwraca eksponaty z tej sali, a gdy sali nie ma, błąd 404. |
| `findById(id)` | Zwraca jeden eksponat albo błąd 404. |
| `create(request)` | Pobiera salę i artystę, sprawdza numer postumentu i czy jest wolny, a potem zapisuje eksponat. |
| `update(id, request)` | Działa jak `create`, ale sprawdza zajętość tylko przy przenoszeniu, żeby eksponat nie blokował sam siebie. Nadpisuje wszystkie pola. |
| `delete(id)` | Usuwa eksponat albo zwraca 404. |
| `getExhibit(id)` (prywatna) | Zwraca encję albo rzuca `NotFoundException`. |
| `findArtistOrNull(artistId)` (prywatna) | Dla `null` zwraca `null`. W przeciwnym razie pobiera artystę, a gdy go nie ma, zwraca 404. |
| `checkSlot(room, slot)` (prywatna) | Rzuca `BusinessRuleException` (409), gdy numer postumentu jest poza salą. |

### `ArtistService`

| Metoda | Co robi |
|---|---|
| `ArtistService(artistRepository, exhibitRepository)` | Konstruktor. |
| `findAll()` | Zwraca wszystkich artystów. |
| `findById(id)` | Zwraca jednego artystę albo błąd 404. |
| `create(request)` | Tworzy artystę. |
| `update(id, request)` | Zmienia nazwę i biografię. |
| `delete(id)` | Usuwa artystę. Gdy ma przypisane eksponaty, zwraca 409. |
| `getArtist(id)` | Zwraca encję `Artist` albo rzuca `NotFoundException`. Korzysta z niej też `ExhibitService`. |

### `ModelStorageService`

Zapisuje pliki 3D na dysku. Nie korzysta z bazy, więc nie ma `@Transactional`.

| Metoda | Co robi |
|---|---|
| `ModelStorageService(modelsDir)` | Odczytuje `app.models.dir` z `application.properties` i zamienia na ścieżkę bezwzględną. |
| `store(file)` | Odrzuca pusty plik i rozszerzenia inne niż `.glb` i `.gltf`, zapisuje plik pod losową nazwą (UUID) i zwraca `ModelUploadResponse` z adresem. |
| `getModelsDir()` | Zwraca folder z modelami. Korzysta z tego `WebConfig`. |

---

## 7. Kontrolery – pakiet `controller`

Kontrolery nie mają logiki. Odbierają żądanie, wywołują serwis i zwracają wynik.

Adnotacje na parametrach metod:

- `@PathVariable` pobiera wartość z adresu, np. `id` z `/api/rooms/5`.
- `@RequestBody` zamienia JSON z żądania na obiekt.
- `@RequestParam` pobiera parametr, np. `roomId` z `?roomId=1`, albo plik z formularza.

### `RoomController` (`/api/rooms`) i `ArtistController` (`/api/artists`)

Oba mają taki sam układ metod. Pierwszy korzysta z `RoomService`, drugi z `ArtistService`.

| Metoda | Żądanie | Kod sukcesu | Co robi |
|---|---|---|---|
| konstruktor | | | Przyjmuje odpowiedni serwis. |
| `getAll()` | `GET /` | 200 | Zwraca listę. |
| `getById(id)` | `GET /{id}` | 200 | Zwraca jeden obiekt. |
| `create(request)` | `POST /` | 201 | Tworzy obiekt. |
| `update(id, request)` | `PUT /{id}` | 200 | Zmienia obiekt. |
| `delete(id)` | `DELETE /{id}` | 204 | Usuwa obiekt, odpowiedź jest bez treści. |

### `ExhibitController` (`/api/exhibits`)

| Metoda | Żądanie | Kod sukcesu | Co robi |
|---|---|---|---|
| `ExhibitController(exhibitService)` | | | Konstruktor. |
| `getAll(roomId)` | `GET /` lub `GET /?roomId=1` | 200 | Zwraca wszystkie eksponaty albo te z jednej sali. |
| `getById(id)` | `GET /{id}` | 200 | Zwraca jeden eksponat. |
| `getCategories()` | `GET /categories` | 200 | Zwraca listę kategorii, np. do pola wyboru w formularzu. |
| `create(request)` | `POST /` | 201 | Tworzy eksponat. |
| `update(id, request)` | `PUT /{id}` | 200 | Zmienia albo przenosi eksponat. |
| `delete(id)` | `DELETE /{id}` | 204 | Usuwa eksponat. |

Adres `/categories` nie jest mylony z `/{id}`, bo Spring wybiera najpierw dokładnie pasujący adres.

### `ModelFileController` (`/api/models`)

| Metoda | Żądanie | Kod sukcesu | Co robi |
|---|---|---|---|
| `ModelFileController(modelStorageService)` | | | Konstruktor. |
| `upload(file)` | `POST /` (`multipart/form-data`, pole `file`) | 201 | Przekazuje plik do `ModelStorageService`. |

Pobieranie plików (`GET /models/{nazwa}`) nie ma metody w kontrolerze. Obsługuje je Spring na
podstawie ustawień z `WebConfig`.

---

## 8. Wyjątki – pakiet `exception`

Serwis, który napotka problem, rzuca wyjątek, a `GlobalExceptionHandler` zamienia go na odpowiedź
JSON. Dzięki temu kontrolery nie potrzebują bloków `try/catch`.

### `NotFoundException`

| Metoda | Co robi |
|---|---|
| `NotFoundException(resource, id)` | Tworzy komunikat, np. `Sala o id 5 nie istnieje`. Kończy się kodem 404. |

### `BusinessRuleException`

| Metoda | Co robi |
|---|---|
| `BusinessRuleException(message)` | Oznacza złamanie reguły biznesowej, np. zajęty postument. Kończy się kodem 409. |

### `ErrorResponse` (rekord)

Format odpowiedzi z błędem: `status`, `error`, `message`, `fieldErrors`, `timestamp`.

| Metoda | Co robi |
|---|---|
| `of(status, error, message)` | Tworzy błąd z pustym `fieldErrors` i bieżącym czasem. |

### `GlobalExceptionHandler`

`@RestControllerAdvice` oznacza, że klasa obsługuje wyjątki ze wszystkich kontrolerów, a
`@ExceptionHandler` wskazuje, którą metodę wywołać dla danego wyjątku.

| Metoda | Obsługiwany wyjątek | Kod |
|---|---|---|
| `handleNotFound(ex)` | `NotFoundException` | 404 |
| `handleBusinessRule(ex)` | `BusinessRuleException` | 409 |
| `handleIllegalArgument(ex)` | `IllegalArgumentException`, np. zły typ pliku | 400 |
| `handleUnreadable(ex)` | `HttpMessageNotReadableException`: nieczytelny JSON lub zła wartość enuma | 400 |
| `handleValidation(ex)` | `MethodArgumentNotValidException`: błędy `@Valid`, z wypełnionym `fieldErrors` | 400 |
| `build(status, message)` (prywatna) | Pomocnicza, buduje odpowiedź z `ErrorResponse`. | |

Pozostałe błędy, np. 405, 413, 415 albo nieznany adres, obsługuje sam Spring, więc mają jego
domyślny format.

---

## 9. Konfiguracja – pakiet `config`

### `WebConfig`

| Metoda | Co robi |
|---|---|
| `WebConfig(allowedOrigins, modelStorageService)` | Odczytuje `app.cors.allowed-origins` i przyjmuje serwis z folderem modeli. |
| `addCorsMappings(registry)` | Pozwala frontendowi z dozwolonego adresu wywoływać `/api/**` oraz pobierać `/models/**`. |
| `addResourceHandlers(registry)` | Udostępnia pliki z folderu modeli pod adresem `/models/**`. |

Obie metody z `add...` wywołuje Spring podczas startu. Pochodzą z interfejsu `WebMvcConfigurer`.

### `DataInitializer`

Implementuje `CommandLineRunner`, więc Spring wywołuje go raz, zaraz po starcie aplikacji.

| Metoda | Co robi |
|---|---|
| `DataInitializer(roomRepository, artistRepository, exhibitRepository)` | Konstruktor. |
| `run(args)` | Gdy w bazie są już sale, nic nie robi. W przeciwnym razie dodaje 3 sale, 2 artystów i 3 eksponaty bez modeli 3D. |

---

## 10. Testy

### `ApiIntegrationTest` (`src/test/java`)

Uruchamia całą aplikację z tymczasowym PostgreSQL i wysyła żądania przez `MockMvc`, bez prawdziwego
serwera. Wspólna baza nie jest używana, a dzięki `@Transactional` zmiany są cofane po każdym teście.

| Element | Co robi |
|---|---|
| `databaseProperties(registry)` | Uruchamia tymczasowy PostgreSQL i podaje Springowi jego adres zamiast danych z `.env`. |

| Metoda | Co sprawdza |
|---|---|
| `returnsSeededRooms()` | Lista sal zawiera dane startowe. |
| `createsExhibitAndRejectsOccupiedSlot()` | Eksponat powstaje (201), a drugi na tym samym postumencie jest odrzucany (409). |
| `rejectsSlotOutsideRoom()` | Numer postumentu poza salą daje 409. |
| `validationErrorsReturn400WithFields()` | Pusta nazwa daje 400 i wpis w `fieldErrors.name`. |
| `missingSlotReturns400InsteadOfDefaultingToZero()` | Brak `slot` w `POST` i `PUT` daje 400, a nie postument 0. |
| `missingExhibitReturns404()` | Nieistniejący eksponat daje 404 i poprawny komunikat. |
| `cannotDeleteRoomWithExhibits()` | Usunięcie sali z eksponatami daje 409. |
| `uploadsGlbModelAndRejectsOtherFiles()` | Plik `.glb` jest przyjmowany (201), a `.txt` odrzucany (400). |
| `exhibitJson(name, slot)` (prywatna) | Pomocnicza, buduje JSON eksponatu do testów. |

---

## 11. Baza danych

Dane są w jednej bazie PostgreSQL w chmurze (Neon), więc każdy laptop widzi to samo. Backend czyta
adres, użytkownika i hasło z pliku `backend/.env`.

- **Tabele:** `rooms`, `exhibits` i `artists` tworzy Hibernate na podstawie encji.
- **Dane startowe:** `DataInitializer` dodaje je tylko wtedy, gdy baza nie ma żadnych sal.
- **Podgląd:** w panelu Neon, w zakładkach **Tables** i **SQL Editor**.

### Na co uważać

- **Plik `.env` zawiera hasło.** Trafia na GitHuba, więc repozytorium musi być prywatne.
- **Potrzebny jest internet.** Bez połączenia z bazą backend nie wystartuje.
- **Modele 3D nie są w bazie.** Baza trzyma tylko adres, a plik leży w `backend/uploads/` i trafia na
  drugi laptop dopiero przez commit, push i pull. Backend uruchamiaj z folderu `backend`, bo inaczej
  pliki trafią do innego folderu `uploads`.
- **Obie osoby pracują na tych samych danych.** Usunięcie eksponatu na jednym laptopie usuwa go też na drugim.
- **Zmiany encji działają od razu na wspólnej bazie.** `ddl-auto=update` dodaje nowe tabele i kolumny
  przy starcie aplikacji, także gdy kod nie jest jeszcze na GitHubie.
