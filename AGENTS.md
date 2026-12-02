# Instructions for coding agents (Codex, Claude Code, ...)

Market is an Arabic (RTL) Android app for running a supermarket: inventory,
point of sale, returns, customer debts, bank/wallet transfers, reports.
Kotlin + Jetpack Compose + Room. The app is installed on shop phones and
**updates itself from this repository**, so every change you make can reach
real shops with real data. Follow these rules.

## How a change reaches the phones

1. Make the change in the code, with tests.
2. Raise `"version"` in `release.json` (see "Versions" below) and write the
   `"notes"` in Arabic, in one line, describing what the shop owner will notice.
3. Open a pull request. The owner merges it.
4. `.github/workflows/publish.yml` then tests, builds, signs and commits
   `dist/market.apk` + `dist/update.json`. Phones update on next launch.

Never edit `dist/` yourself, never build or sign a release, never commit any
keystore, password or `keystore.properties`. The signing key exists only in
GitHub Secrets.

## Versions (`release.json`)

- Format `MAJOR.MINOR.PATCH`, each part 0-99. It must be **higher** than the
  version in `dist/update.json`, otherwise nothing is published.
- Bug fix or small change: raise PATCH (1.1.7 -> 1.1.8).
  New feature: raise MINOR and set PATCH to 0 (1.1.8 -> 1.2.0).
- `"mandatory": true` only when the owner asks for a forced update; it blocks
  the app until the update is installed. Otherwise `false`.
- If a change should not be released yet, do not touch `release.json`.

## Checks before opening the pull request

```bash
./gradlew testDebugUnitTest
```

All tests must pass. Add or update tests for what you changed
(`app/src/test/...`: Robolectric + Compose UI tests run on the JVM).
Never delete, skip or weaken a test to make it pass.

## Rules that protect the shops' data

- **Never** change `applicationId` / `namespace` (`com.tareqsoft.market`) or the
  signing setup in `app/build.gradle.kts`: phones would refuse the update and
  shops would have to reinstall, losing their data.
- **Database (Room, `app/src/main/java/com/tareqsoft/market/data/`)**: any change
  to an `@Entity` (new/renamed/removed column or table) needs:
  1. `version` in `MarketDatabase` raised by 1,
  2. a `Migration` added to `ALL_MIGRATIONS` (new columns `NOT NULL DEFAULT ...`
     and `@ColumnInfo(defaultValue = ...)` on the entity),
  3. the new schema JSON in `app/schemas/` committed (Gradle writes it),
  4. a test in `MigrationTest` style that opens the previous version's database
     with data and checks the data survives.
  Never use `fallbackToDestructiveMigration`. Never delete or rename a column
  without migrating its data.
- Money is `Long` in minor units (1250 = 12.50). Use `Money.parse/format`.
  Quantities are `Double`. Ids are UUID strings.
- Operations touching several tables go through `MarketRepository` inside
  `db.withTransaction`.

## UI rules

- The whole UI is Arabic and right-to-left. Write user-facing text in Arabic,
  plain and short, naming what the shop owner sees (not technical words).
- One typeface: IBM Plex Sans Arabic (`ui/Theme.kt`). Use `MaterialTheme`
  colors and typography; the palette and their meanings are in `ui/Theme.kt`.
- Screens use `ScreenScaffold` so content stays above the phone's navigation
  bar; main actions use `PrimaryActionButton`; touch targets at least 48dp.
- Codes and numbers that must read left to right (USSD codes, barcodes) use
  `LtrCode`.

## Project map

- `data/` entities, DAOs, `MarketDatabase` (migrations), `MarketRepository`
- `ui/screens/` one file per area (POS, inventory, customers, reports, ...)
- `ui/` theme, shared components, icons, qamariya header, mandatory update gate
- `update/Updater.kt` self-update from `dist/update.json` (do not change the URL)
- `util/` money/qty formatting, settings, SMS reminders, wallet QR
- `scripts/publish.sh` release build (used by the publish workflow)
