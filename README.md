# Ghore Phera

Personal trip-home companion for a Bangladeshi expat flying to Dhaka on the 25th of Ramadan.

**Stack:** Kotlin · Jetpack Compose (Material 3) · Room · DataStore · Hilt · Navigation Compose  
**Target:** Samsung Galaxy S24 Ultra (Android 14)

## Phase 1 (this PR)

- Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`)
- Dark theme tokens, Instrument Serif / DM Sans / DM Mono
- Navigation shell with text+dot bottom bar
- **Countdown** screen (live second ticker, Ramadan grid via `HijrahChronology`, gift/budget stats, best-fare banner)
- Settings (DataStore) — long-press hero or gear icon
- Room seed for gifts/souvenirs/flights (Flights/Gifts/Souvenirs tabs are placeholders until the next pass)

## Build in Android Studio

1. Open this folder as an Android Studio project.
2. Let Gradle sync (AGP 8.5 / Kotlin 2.0).
3. Run on a device/emulator API 26+, or:

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Sideload on Galaxy S24 Ultra

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Enable **Developer options → USB debugging** first.

## Defaults

| Setting | Value |
|---------|-------|
| Departure | 2027-03-04 02:15 local |
| Route | JFK → DAC |
| Maghrib | 18:20 |
| Gift budget | $900 |
| USD→BDT | 122 |
| Baggage | 46 kg |

## Please build now

Sync + **Run** (or `./gradlew assembleDebug`) and paste any Android Studio / Gradle errors back here before we move on to Flights.
