# Przemowa: Wirtualna galeria 3D

Czas: około 5 minut. Backend i baza już działają, a frontend jest na razie planem, dlatego
w tej części mów „planuję”, a nie „zrobiłem”.

---

## 1. Czym jest projekt

Mój projekt to wirtualna galeria 3D, czyli muzeum w przeglądarce. Użytkownik wchodzi do sali, widzi
postumenty z modelami 3D, klika wybrany eksponat i ogląda jego szczegóły. Może też dodać nowy
eksponat, edytować go albo usunąć.

Aplikacja składa się z trzech części: frontendu, czyli tego, co widzi użytkownik, backendu, czyli
logiki, oraz bazy danych. Backend i baza są już gotowe, a teraz zaczynam frontend.

## 2. Backend

Backend napisałem w Javie 25 i Spring Boocie. Udostępnia REST API, czyli zestaw adresów, pod które
frontend wysyła żądania HTTP, a w odpowiedzi dostaje dane w formacie JSON.

Kod podzieliłem na warstwy. Kontroler odbiera żądanie, serwis sprawdza reguły i wykonuje logikę,
a repozytorium czyta i zapisuje dane w bazie. Każda warstwa ma jedno zadanie, więc łatwiej znaleźć
błąd i coś zmienić.

Używam też DTO, czyli osobnych obiektów opisujących dane wysyłane i odbierane przez API. Dzięki temu
frontend dostaje tylko to, czego potrzebuje, a encję bazy mogę zmieniać niezależnie od formatu JSON.

Backend pilnuje reguł biznesowych. Na jednym postumencie może stać tylko jeden eksponat, nie można
usunąć sali, w której coś stoi, a błędne dane dostają czytelny komunikat i odpowiedni kod HTTP.
Całe API sprawdzam testami integracyjnymi.

## 3. Baza danych

Dane trzymam w PostgreSQL, w usłudze chmurowej Neon. Wybrałem chmurę, bo pracuję na dwóch laptopach
i oba muszą widzieć te same dane. Na początku miałem bazę H2 w pliku, ale wtedy każdy laptop miałby
własną kopię.

Baza ma trzy główne tabele: sale, eksponaty i artystów. Jedna sala ma wiele eksponatów, a eksponat
może mieć przypisanego artystę, ale nie musi. Dla każdego eksponatu zapisuję między innymi nazwę,
kategorię, numer postumentu i adres modelu 3D.

Nie piszę tabel ręcznie w SQL. Korzystam z JPA i Hibernate, które tworzą je na podstawie klas Javy,
czyli encji. Wszystkie encje dziedziczą po abstrakcyjnej klasie `BaseEntity`, która daje im
identyfikator, więc nie powtarzam tego pola w każdej klasie.

Same pliki modeli nie są w bazie, tylko w folderze na serwerze. W bazie zapisuję tylko adres pliku,
dzięki czemu baza pozostaje mała.

## 4. Frontend, który planuję

Frontend planuję napisać w React z TypeScriptem, a projekt postawić na narzędziu Vite.

React pozwala budować interfejs z komponentów, czyli osobnych klocków, takich jak lista sal albo
formularz eksponatu. Gdy zmieniają się dane, React sam odświeża potrzebną część widoku.

TypeScript dodaje do JavaScriptu typy. Opiszę w nim dane z API, więc jeśli pomylę nazwę pola, edytor
pokaże błąd jeszcze przed uruchomieniem aplikacji.

Frontend będzie działał na porcie 5173, a backend na 8080. Dla przeglądarki to dwie różne strony,
dlatego w backendzie mam już ustawiony CORS, który pozwala frontendowi korzystać z API.

## 5. Three.js

Najważniejszą częścią będzie grafika 3D, do której użyję biblioteki Three.js. Przeglądarka ma do
rysowania 3D technologię WebGL, która korzysta z karty graficznej, ale pisanie w niej bezpośrednio
jest bardzo pracochłonne. Three.js daje wygodniejsze narzędzia.

Scena w Three.js opiera się na kilku elementach. **Scena** to świat, w którym umieszczam wszystkie
obiekty. **Kamera** decyduje, skąd na niego patrzymy. **Renderer** zamienia to na obraz na ekranie.
Obiekt, czyli **mesh**, składa się z **geometrii**, która określa kształt, i **materiału**, który
określa wygląd. Potrzebne są też **światła**, bo bez nich większość materiałów będzie po prostu czarna.

Scena jest rysowana wiele razy na sekundę, w tak zwanej pętli renderowania, dlatego ruch kamery i
animacje są płynne.

Żeby dobrze połączyć to z Reactem, planuję użyć React Three Fiber, dzięki któremu obiekty 3D zapisuję
jak zwykłe komponenty, oraz biblioteki drei z gotowymi pomocnikami.

## 6. Jak będzie działać galeria

Działanie będzie proste. Frontend pobierze z API dane sali i jej eksponaty. Na podstawie liczby
postumentów narysuje je w scenie, na przykład po okręgu, a na każdym ustawi eksponat według numeru
postumentu.

Modele będą w formacie glTF, czyli w plikach `.glb` lub `.gltf`, który jest popularnym formatem 3D
dla stron internetowych. Będę je ładować helperem `useGLTF`, a jeśli eksponat nie ma jeszcze modelu,
pokażę zastępczą bryłę.

Kliknięcie w obiekt 3D wymaga sprawdzenia, w co trafił kursor. Służy do tego raycasting: od kamery,
przez punkt kliknięcia, prowadzony jest niewidzialny promień, a program sprawdza, który obiekt przeciął.
Po kliknięciu otworzy się panel ze szczegółami i przyciskami edycji oraz usuwania.

Dodawanie eksponatu będzie miało dwa kroki. Najpierw frontend wyśle plik modelu do backendu i dostanie
jego adres, a potem zapisze eksponat razem z tym adresem. Ten mechanizm jest już gotowy po stronie backendu.

## 7. Podsumowanie

Podsumowując, mam gotowy i przetestowany backend oraz bazę danych w chmurze. Kolejny krok to frontend
w React i scena 3D w Three.js, a na końcu połączenie ich z API. Później mogę dodać na przykład
logowanie administratora, wyszukiwanie eksponatów i dokumentację API. Dziękuję.

---

# Ściąga (nie do czytania na głos)

## Pojęcia

| Pojęcie | Jednym zdaniem |
|---|---|
| **REST API** | Adresy HTTP, przez które frontend rozmawia z backendem. |
| **Encja** | Klasa Javy odpowiadająca tabeli w bazie. |
| **DTO** | Obiekt opisujący dane wysyłane i odbierane przez API. |
| **Hibernate / JPA** | Zapisują obiekty Javy w bazie, bez ręcznego pisania SQL. |
| **CORS** | Zasada, która określa, czy strona z innego adresu może korzystać z API. |
| **Komponent** | Osobny kawałek interfejsu w React. |
| **WebGL** | Technologia przeglądarki do rysowania grafiki przez kartę graficzną. |
| **Three.js** | Biblioteka JavaScript ułatwiająca tworzenie grafiki 3D na WebGL. |
| **Mesh** | Obiekt 3D: geometria i materiał. |
| **Raycasting** | Wykrywanie, w który obiekt trafia promień, np. przy kliknięciu. |
| **glTF / GLB** | Format modeli 3D. `.glb` to wersja zapisana w jednym pliku binarnym. |

## Możliwe pytania

**Dlaczego PostgreSQL, a nie H2?**
Pracuję na dwóch laptopach i oba muszą widzieć te same dane, a baza H2 w pliku dawała każdemu osobną kopię.

**Dlaczego nie pokazujesz encji bezpośrednio przez API?**
Bo DTO pozwala wysłać tylko potrzebne dane i zmieniać encję bez zmiany formatu JSON.

**Czym różni się Three.js od WebGL?**
WebGL to niskopoziomowa technologia przeglądarki, a Three.js to biblioteka, która ułatwia korzystanie z niej.

**Czym jest React Three Fiber?**
To sposób pisania sceny Three.js w postaci komponentów React. Pod spodem nadal działa Three.js.

**Dlaczego modele nie są w bazie?**
Pliki 3D mogą mieć nawet kilkadziesiąt MB, więc w bazie zapisuję tylko adres, a plik trzymam w folderze.

**Czy frontend już działa?**
Jeszcze nie. Gotowe są backend i baza, a frontend jest kolejnym etapem.

**Co się stanie, gdy dwa eksponaty mają stanąć na jednym postumencie?**
Serwis to sprawdza i zwraca błąd 409. Dodatkowo baza ma ograniczenie unikalności na parę sala i postument.
