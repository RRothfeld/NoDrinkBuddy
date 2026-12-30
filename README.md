<div align="center">

<img src="docs/logo.png" alt="No-Drink Buddy Logo" width="112" />

# No-Drink Buddy

**English** · [Deutsch](docs/README.de.md) · [Français](docs/README.fr.md)

**Track alcohol-free days calmly — and reach a trusted buddy in one tap when the urge hits.**

A lightweight, high-contrast, senior-friendly Android app to log and reduce alcohol consumption — **free, ad-free, 100% offline, multilingual (EN / DE / FR) & Open Source (FOSS)**.

[![License: MIT](https://img.shields.io/badge/License-MIT_(FOSS)-175C45?style=for-the-badge)](LICENSE)
[![Ads & Tracking: None](https://img.shields.io/badge/Ads_%26_Tracking-None_(100%25_Offline)-1B4978?style=for-the-badge)](#privacy--open-source)
[![Languages: EN | DE | FR](https://img.shields.io/badge/Languages-EN_%7C_DE_%7C_FR-175C45?style=for-the-badge)](#features)
[![Android: 8.0+](https://img.shields.io/badge/Android-8.0%2B_(API_26%E2%80%9335)-36433C?style=for-the-badge)](#installation-in-3-steps)
[![Latest Release](https://img.shields.io/badge/Release-v1.5.0-1B4978?style=for-the-badge)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)

---

### ⬇️ Download the Latest Android APK

<h2><a href="https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk">📥 Download No-Drink-Buddy-v1.5.0.apk</a></h2>

<sub>
  <strong>Version 1.5.0</strong> &nbsp;·&nbsp; Android 8.0 – 15+ &nbsp;·&nbsp; ~110 KB &nbsp;·&nbsp; Signed APK (v2/v3) &nbsp;·&nbsp; <a href="https://github.com/RRothfeld/NoDrinkBuddy/releases/latest">GitHub Releases</a> &nbsp;·&nbsp; Direct file: <a href="dist/No-Drink-Buddy-v1.5.0.apk?raw=true"><code>dist/No-Drink-Buddy-v1.5.0.apk</code></a>
</sub>

</div>

---

## Privacy & Open Source

No-Drink Buddy is built so that sensitive personal health and diary data stays **exclusively on your own phone**:

- **100% Free & Open Source ([MIT License](LICENSE)):** Full source code is publicly auditable — no paywalls, no subscriptions, no in-app purchases.
- **No Ads, No Tracking, No Account:** No ad SDKs, no analytics, no telemetry, no cloud lock-in, no sign-up required.
- **Technically Guaranteed 100% Offline:** The app does **not even request the `INTERNET` permission** in [`AndroidManifest.xml`](AndroidManifest.xml). Android blocks any network access at the OS level.
- **Zero Third-Party Dependencies:** Built purely on the native Android SDK (`~110 KB` APK) — easy to inspect and compile yourself.

---

## Screenshots

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/screenshots/en/01_today_buddy.png" alt="Today – Buddy call button and streak" width="210" /><br/>
      <strong>1. Buddy Help &amp; Streak</strong><br/>
      <sub>One-tap call button, 7-day strip &amp; milestones</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/en/02_today_logging.png" alt="Today – Quick drink logging" width="210" /><br/>
      <strong>2. Quick Logging</strong><br/>
      <sub>Large 2×2 amount buttons, customizable</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/en/03_diary_calendar.png" alt="Diary – Monthly calendar and stats" width="210" /><br/>
      <strong>3. Diary &amp; Calendar</strong><br/>
      <sub>Monthly overview, pure alcohol &amp; daily list</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/en/04_settings.png" alt="Settings – 5 collapsible categories" width="210" /><br/>
      <strong>4. Settings &amp; Languages</strong><br/>
      <sub>5 categories, buddy priority, EN/DE/FR &amp; CSV</sub>
    </td>
  </tr>
</table>

<sub>*Note: Screenshots show fictional sample data (names, phone numbers, and diary entries).*</sub>

---

## Installation in 3 Steps

Requires **Android 8.0 (API 26)** or newer.

1. **Download the APK:** Download [**`No-Drink-Buddy-v1.5.0.apk`**](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk) directly onto your Android phone.
2. **Install:** Open the downloaded file and allow **"Install unknown apps"** once for your browser or file manager.
3. **Set up:** Open the app, go to **Settings → 1. No-Drink Buddies & Help**, add one or more trusted contacts (manually or from your contacts), and optionally allow direct phone calls.

> **Seamless Updates:** All official releases are signed with the same release key. Installing a newer APK updates your existing app without losing any diary entries or buddies.
>
> **SMS note (Android 13+):** Android restricts background SMS for sideloaded apps by default. No-Drink Buddy therefore opens your usual SMS app pre-filled with all buddies and your help message — or lets you share the text to any installed messenger (Signal, WhatsApp, Threema, etc.). Direct sending can optionally be enabled in Android App info via *"Allow restricted settings"*.

---

## Features

### Today (`Today`)
- **Large Deep-Blue "Call No-Drink Buddy" Button:** Immediately calls your `#1 Main Buddy` when you feel the urge to drink.
- **Simple Follow-Up for Multiple Buddies:** If Buddy `#1` doesn't pick up and you return to the app, a clear follow-up card appears (*"Didn't reach [Name]?"*) to call Buddy `#2` or send a message to all buddies.
- **Message All Buddies:** Opens your SMS app pre-filled or shares the help text to any messenger.
- **Calm, Minimalist Gamification:** Current alcohol-free streak, achieved milestones (*"Achieved: 2 weeks alcohol-free"*), progress bar to the next goal, **Longest streak**, **Last 30 days**, and **Buddy contacted** counter.
- **Selectable 7-Day Strip & Quick-Add:** Tap any of the last 7 days to log drinks for that day. Large 2-column buttons for **Beer**, **Wine**, and **Spirits** (default: `+10`, `+50`, `+200`, `+500 ml`), date switcher, and **Undo**.

### Diary (`Diary`)
- **Monthly Calendar Overview:** Color-coded days (**Green** = *Alcohol-free*, **Terracotta** = *Drinks logged*). Tap any tracked day to scroll straight to it in the daily list below.
- **30-Day & 7-Day Summary:** Alcohol-free days over the last 30 days plus estimated **pure alcohol in grams** over the last 7 days with an explicit comparison to the previous week.
- **Chronological Daily List:** Alcohol-free days highlighted; drinking days expandable with timestamps, amounts, and delete confirmation.

### Settings (`Settings` – 5 Collapsible Categories)
1. **No-Drink Buddies & Help:** Add manually or from contacts, reorder priority with `↑` / `↓`, customize the help message template.
2. **Drinks & Quick Buttons:** Customize both the number of buttons (1–8) and milliliter amounts per drink category, plus default alcohol strength (`% ABV`).
3. **Reminders:** Optional daily notification at your chosen time (default `20:00`), automatically rescheduled after phone reboot.
4. **Data Backup (CSV):** Export your full diary as UTF-8 CSV (Excel/LibreOffice-compatible) and import CSV backups (EN/DE/FR compatible) with automatic duplicate protection.
5. **Display, Language & Permissions:** Simple in-app language picker (**System**, **English**, **Deutsch**, **Français**), automatic scaling with the **Android system font size** (great for glasses/larger text), Light & Dark mode, and direct links to display and permission settings.

---

## Permissions Explained

| Permission | Purpose | Required? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Not present** — the app technically cannot connect to the internet. | ❌ Never |
| `CALL_PHONE` | Places a direct call when tapping *"Call No-Drink Buddy"* (without it, the standard dialer opens pre-filled). | Optional |
| `SEND_SMS` | Only needed if you optionally enable direct background SMS (default uses your SMS app or Share sheet without this permission). | Optional |
| `POST_NOTIFICATIONS` | Displays the optional daily reminder notification (Android 13+). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Restores your scheduled daily reminder after restarting your phone. | Automatic |

---

## Build from Source

No-Drink Buddy builds directly with the native **Android SDK 35** (`minSdk 26`, `targetSdk 35`, Java 11 bytecode, zero third-party dependencies).

Prerequisites: **JDK 17/21** and the **Android SDK** (`ANDROID_HOME`, Build-Tools `35.0.0`, Platform `android-35`).

1. Create a local signing keystore once (excluded from git via `.gitignore`):
   ```bash
   mkdir -p signing
   keytool -genkeypair -v \
     -keystore signing/no-drink-buddy-release.jks \
     -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
     -alias nodrinkbuddy
   ```
2. Run all 11 unit tests and build a signed release APK:
   ```bash
   NDB_STORE_PASS="<your-password>" ./build_apk.sh
   ```
   The signed APK is written to `dist/No-Drink-Buddy-v1.5.0.apk`. Official releases are built, tested, signed, and published automatically via [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml).

---

## Changelog

Historical APKs are archived in [`dist/`](dist/).

- **v1.5.0:** Multilingual support (**English**, **Deutsch**, **Français**) across app UI, notifications, date/number formatting, and CSV import; in-app language picker in Settings; automated GitHub Actions build & release pipeline.
- **v1.4.2:** Deep-blue accent palette (`#1B4978` / `#82B6EE`) for the Buddy call button and buddy elements to visually separate them from alcohol-free (green) and drinks logged (terracotta).
- **v1.4.1:** Collision-free stacked streak summary layout on `Today`.
- **v1.4.0:** Clarity overhaul across milestones, start screen (`ml`-only quick entry), pure-alcohol grams & explicit weekly comparison in Diary.
- **v1.3.0:** Customizable quick-add buttons per drink category, 5 collapsible Settings categories, Diary monthly calendar with tap-to-scroll, filled silhouette logo with heart cutout.
- **v1.2.0:** Simplified icon, optional daily reminder with reboot rescheduling, full Android system font-size scaling.
- **v1.1.0:** Selectable 7-day strip, duplicate-safe CSV import, centered bottom bar, senior-friendly 2×2 grid, Android 13+ safe SMS/Share workflow.
- **v1.0.0:** Initial release — diary logging, CSV export, hybrid Buddy call workflow, minimalist gamification, manual buddy ordering.

---

## Notice & License

> **Medical Disclaimer:** No-Drink Buddy is a personal self-help and diary tool and does not replace medical, psychological, or therapeutic advice or treatment. If you need urgent support, please contact a medical professional or a local crisis helpline.

Licensed under the **[MIT License](LICENSE)**.

---

## AI Usage Notice

This app was developed with the assistance of Google Antigravity (Gemini).
