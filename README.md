# ArcheoNoteX

**English** | [Polski](README.pl.md)

[![CI](https://github.com/DoriXon55/archeonotex-mobile/actions/workflows/ci.yml/badge.svg)](https://github.com/DoriXon55/archeonotex-mobile/actions/workflows/ci.yml)
[![License: GPL-3.0-or-later](https://img.shields.io/badge/license-GPL--3.0--or--later-blue)](LICENSE)

Offline-first field documentation app for archaeologists. ArcheoNoteX replaces the paper notebook on excavations and surveys: projects, sites, notes, finds, photos and deadlines live on the phone and work without coverage, and are synchronised with the server when a connection is available.

This repository contains the mobile app (Kotlin Multiplatform, Android). The server lives in [archeonotex-backend](https://github.com/YOUR_GITHUB_USER/archeonotex-backend).


## Features

- **Projects and sites** – a project holds the permit number, permit dates and the report deadline. Each project is split into sites.
- **Field notes** – text notes with GPS coordinates added with one tap, voice dictation and photos.
- **Finds register** – number, name, material, dimensions, weight, condition, context, depth, photos and location of each find.
- **Reminders** – automatic reminders for permit expiry and the report deadline, plus your own reminders.
- **Dashboard** – today's reminders, the site you were last working on and the synchronisation status.
- **Reports** – DOCX documents generated from project data, ready to open in Word or Google Docs.
- **Offline first** – all data is stored locally and every change is queued for synchronisation. Conflicts are resolved on a dedicated screen.
- **Accounts** – Google Sign-In with synchronisation, or a local account that works only on the device. The account can be deleted from the app.
- **Photo backup** – optional upload of photos to the user's own Google Drive.
- **Languages** – Polish and English.

## Architecture

```mermaid
flowchart LR
    subgraph Phone["Android app"]
        UI["Compose UI"] --> VM["ViewModels"]
        VM --> Repo["Repositories"]
        Repo --> DB[("SQLDelight / SQLite")]
        Repo --> Outbox["Sync queue"]
    end
    Outbox -- "HTTPS: /sync/push, /sync/pull" --> API["archeonotex-backend"]
    API --> PG[("PostgreSQL")]
    Phone -- "Sign-In" --> Google["Google Identity"]
    Phone -- "optional photo backup" --> Drive["User's Google Drive"]
```

The app follows a layered structure: `presentation` (Compose screens and ViewModels with state and actions), `domain` (models and repository contracts) and `data` (SQLDelight database, synchronisation, HTTP client). Dependencies are wired with Koin. Every local change is saved in the database together with an entry in the sync queue, so the user never waits for the network.

## Tech stack

| Area | Technology |
| --- | --- |
| Language and platform | Kotlin Multiplatform, Android (minSdk 24, targetSdk 36) |
| UI | Compose Multiplatform, Material 3, Navigation Compose |
| Local database | SQLDelight |
| Dependency injection | Koin |
| Networking | Ktor client, kotlinx.serialization |
| Dates and settings | kotlinx-datetime, multiplatform-settings |
| Sign-in | Android Credential Manager with Sign in with Google |

## Project structure

```text
androidApp/          Android entry point: MainActivity, manifest, launcher icon
shared/
  src/commonMain/    domain, data and presentation code shared by all targets
  src/androidMain/   Android implementations: Google Sign-In, camera, GPS, speech, Drive, permissions
  src/iosMain/       iOS implementations (placeholders)
iosApp/              iOS entry point (Xcode project)
```

Android is the supported platform. The iOS target exists in the project structure, but its platform integrations are not implemented yet.

## Getting started

Requirements: Android Studio with Kotlin Multiplatform support, JDK 17 or newer (CI uses JDK 21) and a device or emulator with Android 7.0 (API 24) or newer.

1. Clone the repository and open it in Android Studio.
2. Run the `androidApp` configuration, or from the command line:

   ```bash
   ./gradlew :androidApp:installDebug
   ```

The app works offline with a local account straight away. Synchronisation needs Google Sign-In and a running backend.

### Google Sign-In

1. In Google Cloud Console, create two OAuth clients in the same project: a **Web** client and an **Android** client (package `com.app.archeonotex` and the SHA-1 of your signing key).
2. Put the Web client ID in `GoogleSignInConfig.WEB_CLIENT_ID` (`shared/src/commonMain/kotlin/com/app/archeonotex/data/google/GoogleSignInConfig.kt`).
3. Use the same Web client ID as `GOOGLE_CLIENT_ID` in the backend.

### Connecting to a local backend

1. Start the backend as described in its README.
2. Check the server address in `shared/src/commonMain/kotlin/com/app/archeonotex/data/remote/ServerConfig.kt`.
3. Forward the port so the phone can reach your computer:

   ```bash
   adb reverse tcp:8080 tcp:8080
   ```

Plain HTTP is allowed only for local addresses in `network_security_config.xml`. Release builds talk to the server over HTTPS.

## Tests and CI

```bash
./gradlew :shared:testAndroidHostTest
./gradlew :androidApp:lintDebug
```

GitHub Actions runs unit tests, Android lint and a debug build on every push to `main` and on every pull request. The debug APK is attached to each successful run. Dependabot opens weekly pull requests with dependency updates.

## License

Copyright (C) 2026 DoriXon55

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. See [LICENSE](LICENSE).

The license covers the source code. It does not grant the right to use the ArcheoNoteX name or logo to identify other products.

## Author

DoriXon55 · archeonotex@gmail.com
