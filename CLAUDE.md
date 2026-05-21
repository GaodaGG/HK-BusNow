# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

HK BusNow (我巴士呢) is an Android app providing real-time Hong Kong bus arrival times for KMB and Citybus routes. It consumes open data from the Hong Kong government [data.gov.hk](https://data.gov.hk) and follows Material Design 3.

## Build System

- **Gradle** with Android Gradle Plugin 8.9.2, using version catalogs (`gradle/libs.versions.toml`).
- **compileSdk 36**, **minSdk 28**, **targetSdk 36**.
- **Java 17** source/target compatibility.
- **Data binding** and **View binding** are enabled.
- Multi-APK splits by ABI (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) plus a universal APK.

### Common Commands

Build debug APK:
```bash
./gradlew assembleDebug
```

Build release APK (requires signing config):
```bash
./gradlew assembleRelease
```

Install debug build on connected device:
```bash
./gradlew installDebug
```

Clean:
```bash
./gradlew clean
```

There are no lint or test commands beyond the default Android Gradle tasks. The project has minimal test coverage (only example unit/instrumented tests).

### Signing

Release signing reads from `keystore.properties` at the project root. In CI, the path is overridden via the `CI_KEYSTORE_PATH` environment variable.

## Architecture

### Package Structure

The code is organized into three top-level packages under `com.gg.busStation`:

- **`data/`** — Plain data models and database schema constants.
  - `data/bus/` — Core models: `Feature`, `Route`, `Stop`, `ETA`, `CompanyData`, `CloudFeature`.
  - `data/layout/` — UI-bound data wrappers like `ListItemData`, `StopItemData`, `SearchViewModel`.
  - `data/reminder/` — `ReminderData`.
  - `data/database/` — `SQLConstants` (raw CREATE TABLE/INDEX strings) and `DBOpenHelper`.

- **`function/`** — Business logic, managers, DAOs, and helpers. This is the bulk of the app logic.
  - `function/database/` — `DataBaseHelper` (singleton providing `SQLiteDatabase`), DAO interfaces, and `*Impl` classes.
  - `function/feature/` — `FeatureManager` (syncs GeoJSON bus data into SQLite), `CompanyManager` (company enum + reflection-based instantiation), `FareManager`.
  - `function/feature/co/` — `Company` interface and per-company implementations (`KMB`, `CTB`, `KMBCTB`, `LWBCTB`, `KMBNWFB`, etc.). Each handles its own ETA API.
  - `function/internet/` — `HttpClientHelper` (OkHttp wrapper) and `JsonToBean` (JSON parsing utilities).
  - `function/location/` — `LocationHelper` and `LocationListener` (Baidu Map SDK for coordinate conversion and distance).
  - `function/reminder/` — `ReminderManager` and `ReminderReceiver` for bus arrival notifications.
  - `BusDataManager.java` — Orchestrates the initial data download/upgrade flow.
  - `SettingsManager.java` — Wraps app settings stored in the SQLite `settings` table.
  - `Tools.java` — General utility methods.

- **`ui/`** — Android UI layer.
  - `ui/activity/` — `MainActivity`, `AboutActivity`, `BaseActivity`.
  - `ui/fragment/` — `HomeFragment`, `SearchFragment`, `SettingsFragment`, `StopBottomSheetDialog`.
  - `ui/adapter/` — `MainAdapter`, `StopListAdapter`.
  - `ui/layout/` — Custom views: `ETAView`, `ListItemView`, `SearchKeyboardView`, `StopItemView`.
  - `ui/dialog/` — `ReminderDialog`.

### Key Architectural Patterns

1. **Raw SQLite (not Room)**  
   The app uses raw `SQLiteDatabase` with a custom `DBOpenHelper`. Schema migrations are manual in `SQLConstants` and `DBOpenHelper.onUpgrade()`. DAOs are hand-written interfaces with `*Impl` classes.

2. **Database Versioning via App Version Code**  
   `DataBaseHelper` uses the app's `versionCode` (derived from `yyyyMMdd`) as the database version. This means installing a newer APK automatically triggers `onUpgrade()`, which is used to apply incremental schema changes.

3. **Company Reflection Pattern**  
   `CompanyManager.getCompanyInstance(String companyCode)` maps a company code string to a concrete `Company` subclass via `Class.forName()`. Some codes are remapped before reflection:
   - `"KMB+CTB"` → `KMBCTB`
   - `"LWB+CTB"` → `LWBCTB`
   - `"KMB+NWFB"` → `KMBNWFB`

4. **Data Initialization Flow**  
   On app start (and periodically), `BusDataManager.initData()` downloads GeoJSON route/fare data from `static.data.gov.hk` and parses it with Gson streaming (`JsonReader`) in batches to keep memory usage low. This populates the `features`, `stops`, `routes`, `fares`, and `company` tables inside a SQLite transaction.

5. **Navigation**  
   The app uses AndroidX Navigation with a single `NavHostFragment` inside `MainActivity`. The bottom navigation bar switches between `HomeFragment` and `SearchFragment`.

### Dependencies

Notable third-party libraries declared in `gradle/libs.versions.toml`:

- **OkHttp** (`5.3.2`) — HTTP client.
- **Gson** (`2.13.2`) — JSON serialization.
- **Baidu Map SDK** (`location` + `util`) — Location and coordinate conversion.
- **Markwon** (`4.6.2`) — Markdown rendering (used for release notes in the in-app updater).
- **Lombok** (`1.18.42`) — Boilerplate reduction (`@Getter`, `@SneakyThrows`, etc.).
- **Material Components** (`1.13.0`) — Material Design 3 widgets.
- **AndroidX Navigation** (`2.9.7`) — Fragment navigation.

## CI/CD

A GitHub Actions workflow (`.github/workflows/android.yml`) runs on pushes/PRs to `master`:
- Sets up JDK 17 (Temurin).
- Builds debug APKs with `./gradlew assembleDebug`.
- Uploads APKs as artifacts.
- Sends a Telegram notification on completion.
