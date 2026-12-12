# ArcheoNoteX

[English](README.md) | **Polski**

[![CI](https://github.com/YOUR_GITHUB_USER/archeonotex-mobile/actions/workflows/ci.yml/badge.svg)](https://github.com/YOUR_GITHUB_USER/archeonotex-mobile/actions/workflows/ci.yml)
[![Licencja: GPL-3.0-or-later](https://img.shields.io/badge/license-GPL--3.0--or--later-blue)](LICENSE)

Aplikacja do dokumentacji terenowej dla archeologów, działająca w trybie offline first. ArcheoNoteX zastępuje papierowy dziennik na wykopaliskach i badaniach powierzchniowych: projekty, stanowiska, notatki, zabytki, zdjęcia i terminy są w telefonie, działają bez zasięgu i synchronizują się z serwerem, gdy pojawi się połączenie.

To repozytorium zawiera aplikację mobilną (Kotlin Multiplatform, Android). Serwer jest w repozytorium [archeonotex-backend](https://github.com/YOUR_GITHUB_USER/archeonotex-backend).

## Praca dyplomowa

Projekt powstał w ramach pracy inżynierskiej *„[TYTUŁ PRACY]”* na [UCZELNIA], [ROK], pod kierunkiem [PROMOTOR].

## Funkcje

- **Projekty i stanowiska** – projekt przechowuje numer pozwolenia, jego daty i termin sprawozdania. Każdy projekt dzieli się na stanowiska.
- **Notatki terenowe** – notatki z jednoklikowym dodawaniem współrzędnych GPS, dyktowaniem głosowym i zdjęciami.
- **Rejestr zabytków** – numer, nazwa, materiał, wymiary, waga, stan zachowania, kontekst, głębokość, zdjęcia i lokalizacja każdego zabytku.
- **Przypomnienia** – automatyczne przypomnienia o końcu pozwolenia i terminie sprawozdania oraz własne przypomnienia.
- **Pulpit** – dzisiejsze przypomnienia, ostatnio używane stanowisko i stan synchronizacji.
- **Sprawozdania** – dokumenty DOCX generowane z danych projektu, gotowe do otwarcia w Wordzie albo Dokumentach Google.
- **Offline first** – wszystkie dane są zapisywane lokalnie, a każda zmiana trafia do kolejki synchronizacji. Konflikty rozwiązuje się na osobnym ekranie.
- **Konta** – logowanie przez Google z synchronizacją albo konto lokalne działające tylko na urządzeniu. Konto można usunąć z poziomu aplikacji.
- **Kopia zdjęć** – opcjonalne wysyłanie zdjęć na własny Dysk Google użytkownika.
- **Języki** – polski i angielski.

## Architektura

```mermaid
flowchart LR
    subgraph Phone["Aplikacja Android"]
        UI["Compose UI"] --> VM["ViewModele"]
        VM --> Repo["Repozytoria"]
        Repo --> DB[("SQLDelight / SQLite")]
        Repo --> Outbox["Kolejka synchronizacji"]
    end
    Outbox -- "HTTPS: /sync/push, /sync/pull" --> API["archeonotex-backend"]
    API --> PG[("PostgreSQL")]
    Phone -- "logowanie" --> Google["Google Identity"]
    Phone -- "opcjonalna kopia zdjęć" --> Drive["Dysk Google użytkownika"]
```

Aplikacja ma strukturę warstwową: `presentation` (ekrany Compose i ViewModele ze stanem i akcjami), `domain` (modele i kontrakty repozytoriów) oraz `data` (baza SQLDelight, synchronizacja, klient HTTP). Zależności łączy Koin. Każda zmiana jest zapisywana w lokalnej bazie razem z wpisem w kolejce synchronizacji, więc użytkownik nigdy nie czeka na sieć.

## Technologie

| Obszar | Technologia |
| --- | --- |
| Język i platforma | Kotlin Multiplatform, Android (minSdk 24, targetSdk 36) |
| Interfejs | Compose Multiplatform, Material 3, Navigation Compose |
| Lokalna baza | SQLDelight |
| Wstrzykiwanie zależności | Koin |
| Sieć | Ktor client, kotlinx.serialization |
| Daty i ustawienia | kotlinx-datetime, multiplatform-settings |
| Logowanie | Android Credential Manager z Sign in with Google |

## Struktura projektu

```text
androidApp/          punkt wejścia Androida: MainActivity, manifest, ikona
shared/
  src/commonMain/    wspólny kod domeny, danych i prezentacji
  src/androidMain/   implementacje Androida: logowanie Google, aparat, GPS, mowa, Dysk, uprawnienia
  src/iosMain/       implementacje iOS (zaślepki)
iosApp/              punkt wejścia iOS (projekt Xcode)
```

Wspieraną platformą jest Android. Cel iOS istnieje w strukturze projektu, ale jego integracje systemowe nie są jeszcze zaimplementowane.

## Uruchomienie

Wymagania: Android Studio ze wsparciem Kotlin Multiplatform, JDK 17 lub nowszy (CI używa JDK 21) oraz urządzenie albo emulator z Androidem 7.0 (API 24) lub nowszym.

1. Sklonuj repozytorium i otwórz je w Android Studio.
2. Uruchom konfigurację `androidApp` albo z wiersza poleceń:

   ```bash
   ./gradlew :androidApp:installDebug
   ```

Aplikacja od razu działa offline z kontem lokalnym. Synchronizacja wymaga logowania przez Google i działającego backendu.

### Logowanie przez Google

1. W Google Cloud Console utwórz w jednym projekcie dwa klienty OAuth: **Web** oraz **Android** (pakiet `com.app.archeonotex` i SHA-1 klucza, którym podpisujesz aplikację).
2. Identyfikator klienta Web wpisz w `GoogleSignInConfig.WEB_CLIENT_ID` (`shared/src/commonMain/kotlin/com/app/archeonotex/data/google/GoogleSignInConfig.kt`).
3. Ten sam identyfikator ustaw w backendzie jako `GOOGLE_CLIENT_ID`.

### Połączenie z lokalnym backendem

1. Uruchom backend zgodnie z jego README.
2. Sprawdź adres serwera w `shared/src/commonMain/kotlin/com/app/archeonotex/data/remote/ServerConfig.kt`.
3. Przekieruj port, żeby telefon widział twój komputer:

   ```bash
   adb reverse tcp:8080 tcp:8080
   ```

Zwykłe HTTP jest dozwolone tylko dla adresów lokalnych w `network_security_config.xml`. Wersja release łączy się z serwerem przez HTTPS.

## Testy i CI

```bash
./gradlew :shared:testAndroidHostTest
./gradlew :androidApp:lintDebug
```

GitHub Actions uruchamia testy jednostkowe, lint Androida i budowanie wersji debug przy każdym pushu na `main` i przy każdym pull requeście. Plik APK w wersji debug jest dołączany do każdego udanego przebiegu. Dependabot co tydzień otwiera pull requesty z aktualizacjami zależności.

## Licencja

Copyright (C) 2026 [IMIĘ I NAZWISKO]

Kod jest udostępniony na licencji GNU General Public License w wersji 3 lub, według twojego wyboru, dowolnej późniejszej wersji. Wiążący jest angielski tekst licencji w pliku [LICENSE](LICENSE).

Licencja obejmuje kod źródłowy i nie daje prawa do używania nazwy ani logo ArcheoNoteX do oznaczania innych produktów.

## Autor

[IMIĘ I NAZWISKO] · [ADRES E-MAIL KONTAKTOWY]
