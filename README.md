# No-Drink Buddy

**English** · [Deutsch](docs/README.de.md) · [Français](docs/README.fr.md)

**A lightweight, high-contrast alcohol diary & buddy-call app for Android — free, ad-free, 100% offline & Open Source (FOSS).**

[![License: MIT](https://img.shields.io/badge/License-MIT%20(FOSS)-175C45.svg)](LICENSE)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84.svg)](#installation)
[![No Ads or Tracking](https://img.shields.io/badge/Ads%20%26%20Tracking-None-2E7D32.svg)](#privacy--foss)
[![Languages](https://img.shields.io/badge/Languages-EN%20%7C%20DE%20%7C%20FR-1B4978.svg)](#features)
[![Latest Release](https://img.shields.io/badge/Release-v1.5.0-B84B24.svg)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)

---

> ### Download the Latest Android APK
>
> **[Download No-Drink-Buddy-v1.5.0.apk (GitHub Release)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk)**
>
> All releases: **[GitHub Releases](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)** · Direct file in repo: [`dist/No-Drink-Buddy-v1.5.0.apk`](dist/No-Drink-Buddy-v1.5.0.apk)

---

## Privacy & FOSS

- **100% Free & Open Source:** Licensed under the [MIT License](LICENSE) — the entire source code is publicly auditable.
- **No Ads, No Subscriptions, No In-App Purchases.**
- **Zero Tracking & No Account:** No analytics SDKs, no cloud lock-in, no sign-up required.
- **100% Offline:** No-Drink Buddy does not even request the `INTERNET` permission in [`AndroidManifest.xml`](AndroidManifest.xml). All diary entries and buddies remain strictly on your device and can be backed up anytime as open CSV files.

## Screenshots

| Buddy Help & Streak | Quick Logging | Diary & Calendar | Settings & Languages |
| :---: | :---: | :---: | :---: |
| ![Today screen – Buddy help and streak](docs/screenshots/en/01_today_buddy.png) | ![Today screen – Quick logging](docs/screenshots/en/02_today_logging.png) | ![Diary screen – Monthly calendar](docs/screenshots/en/03_diary_calendar.png) | ![Settings screen](docs/screenshots/en/04_settings.png) |

## Features

- **One-Tap Buddy Call Button:** Large deep-blue *"Call No-Drink Buddy"* button calls your `#1 Main Buddy` immediately when the urge to drink hits.
- **Simple Multi-Buddy Follow-Up:** If Buddy `#1` doesn't pick up and you return to the app, a follow-up card offers one-tap calling for Buddy `#2` or messaging all buddies. Reorder buddies anytime with `↑` / `↓`.
- **Message All Buddies:** Opens your SMS app pre-filled with all buddies and a customizable help text, or shares the message to any installed messenger (Signal, WhatsApp, Threema, etc.).
- **Minimalist Gamification:** Calm display of your current alcohol-free streak, achieved milestones (*"Achieved: 2 weeks alcohol-free"*), progress bar to the next goal, **Longest streak**, **Last 30 days**, and **Buddy contacted** counter.
- **Selectable 7-Day Strip & Quick Logging:** Tap any of the last 7 days to log drinks for that day. Large 2×2 buttons for **Beer**, **Wine**, and **Spirits** (default `+10`, `+50`, `+200`, `+500 ml`), customizable in count (1–8) and amounts per category, plus **Undo**.
- **Monthly Calendar & Diary:** Color-coded calendar (**Green** = *Alcohol-free*, **Terracotta** = *Drinks logged*) with tap-to-scroll into the chronological daily list, 30-day dry-day counter, and 7-day pure alcohol estimate (`g`) with explicit week-over-week comparison.
- **Daily Reminders:** Optional friendly daily notification at your chosen time (default `20:00`), automatically rescheduled after phone reboot.
- **CSV Export & Import:** Export your full diary as UTF-8 CSV and import backups (EN / DE / FR compatible) with automatic duplicate protection.
- **Accessible, Multilingual & Dark Mode:** Available in **English**, **Deutsch**, and **Français** (automatic system language or selectable directly in Settings), scales automatically with the **Android system font size** (great for glasses/larger text), and supports Light & Dark themes.

## Installation

Requires **Android 8.0 (API 26)** or newer.

1. Download the latest APK using the link above ([`No-Drink-Buddy-v1.5.0.apk`](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk)).
2. Open the downloaded file on your Android phone (from your notification shade or *Downloads* app).
3. If prompted for the first time, allow **"Install unknown apps"** for your browser or file manager.
4. Tap **Install** — then add at least one buddy under **Settings → 1. No-Drink Buddies & Help**.

> **Seamless Updates:** All official releases are signed with the same release keystore. Newer APKs can be installed directly over your existing app without losing any diary entries or buddies.
>
> **SMS Note (Android 13+):** Android restricts silent background SMS for sideloaded apps by default. No-Drink Buddy therefore opens your usual SMS app pre-filled with all recipients & text — or lets you share the text with any other app. Direct sending can optionally be enabled in Android App info via *"Allow restricted settings"*.

## Permissions

| Permission | Purpose | Required? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Not present** — the app technically cannot connect to the internet. | Never |
| `CALL_PHONE` | Direct call when tapping *"Call No-Drink Buddy"* (otherwise opens the pre-filled dialer). | Optional |
| `SEND_SMS` | Only if direct background SMS is optionally enabled (default uses your SMS app or Share menu). | Optional |
| `POST_NOTIFICATIONS` | Displays the optional daily reminder notification (Android 13+). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Restores your scheduled daily reminder after restarting your phone. | Automatic |

## Build from Source

Requirements: JDK 17+ (JDK 21 recommended) and Android SDK (API 35, Build-Tools `35.0.0`). Zero third-party dependencies.

```bash
mkdir -p signing
keytool -genkeypair -v \
  -keystore signing/no-drink-buddy-release.jks \
  -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
  -alias nodrinkbuddy

NDB_STORE_PASS="<your-password>" ./build_apk.sh
```

### Project Structure

- `src/main/java/de/nodrinkbuddy/app/data/` – SQLite database (`AppDatabaseHelper`), preferences, CSV exporter & multilingual importer
- `src/main/java/de/nodrinkbuddy/app/domain/` – Streak & pure-alcohol stats (`DiaryStatsCalculator`), buddy ordering, custom quick amounts, calendar grid, reminder scheduling
- `src/main/java/de/nodrinkbuddy/app/ui/` – Telephony/SMS/Share helpers (`BuddyTelephonyHelper`), notifications (`ReminderScheduler`), language helper (`LocaleHelper`), native UI kit
- `src/main/java/de/nodrinkbuddy/app/` – `MainActivity` (Today, Diary, Settings) & `ReminderReceiver`
- `src/test/java/de/nodrinkbuddy/app/DomainTests.java` – 11 JVM unit tests
- `.github/workflows/build-apk.yml` – Automated CI testing, APK signing & GitHub Release publishing

## License

This project is licensed under the [MIT License](LICENSE).

> **Medical Disclaimer:** No-Drink Buddy is a personal self-help and diary tool and does not replace medical, psychological, or therapeutic advice or treatment.

## AI Assistance Note

This app was developed with the assistance of **Google Antigravity (Gemini)**.
