# Ghore Phera

Personal trip-home companion for a Bangladeshi expat flying to Dhaka on the 25th of Ramadan.

**Stack:** Kotlin · Jetpack Compose (Material 3) · Room · DataStore · Hilt · Navigation Compose  
**Target:** Samsung Galaxy S24 Ultra (Android 14)

## Features

1. **Countdown** — live second ticker, Hijri Ramadan grid, gift/budget stats, best-fare banner  
2. **Flights** — seeded offers, nearby dates, sort pills, expand-to-book (Custom Tabs), price-alert + sparkline + WorkManager  
3. **Gifts** — per-person accordion, checkboxes (haptic), budget bar, add idea/person sheets, swipe-to-delete + undo  
4. **Souvenirs** — weight vs baggage allowance, packed checkboxes, add sheet, swipe-to-delete + undo  
5. **Settings** — departure, airports, Hijri label, maghrib, budget, FX rate, baggage (DataStore)

## Build

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Sideload (Galaxy S24 Ultra)

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Defaults: **2027-03-04 02:15** · **JFK → DAC** · maghrib **18:20** · budget **$900** · **122 BDT** · **46 kg**
