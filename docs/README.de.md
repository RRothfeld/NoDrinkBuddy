# No-Drink Buddy

[English](../README.md) · **Deutsch** · [Français](README.fr.md)

**Schlankes, kontrastreiches Alkohol-Tagebuch mit Buddy-Anrufknopf für Android – kostenlos, werbefrei, 100 % offline & Open Source (FOSS).**

[![Lizenz: MIT](https://img.shields.io/badge/Lizenz-MIT%20(FOSS)-175C45.svg)](../LICENSE)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84.svg)](#installation)
[![Keine Werbung](https://img.shields.io/badge/Werbung%20%26%20Tracking-Keine-2E7D32.svg)](#datenschutz--foss)
[![Sprachen](https://img.shields.io/badge/Sprachen-EN%20%7C%20DE%20%7C%20FR-1B4978.svg)](#funktionen)
[![Aktuelle Version](https://img.shields.io/badge/Release-v1.5.0-B84B24.svg)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)

---

> ### Aktuelle Android-APK herunterladen
>
> **[No-Drink-Buddy-v1.5.0.apk direkt herunterladen (GitHub Release)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk)**
>
> Alle Releases: **[GitHub Releases](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)** · Direkt im Repository: [`dist/No-Drink-Buddy-v1.5.0.apk`](../dist/No-Drink-Buddy-v1.5.0.apk)

---

## Datenschutz & FOSS

- **100 % kostenlos & Open Source:** Unter der [MIT-Lizenz](../LICENSE) veröffentlicht – der komplette Quellcode ist offen einsehbar.
- **Keine Werbung, keine Abos, keine In-App-Käufe.**
- **Kein Tracking & kein Account:** Keine Analyse-SDKs, keine Cloud-Pflicht, keine Anmeldung.
- **100 % Offline:** No-Drink Buddy fordert im [`AndroidManifest.xml`](../AndroidManifest.xml) **keine Internet-Berechtigung** an. Alle Tagebuchdaten und Buddies bleiben ausschließlich lokal auf deinem Gerät und lassen sich jederzeit als offene CSV-Datei sichern.

## Beispiel-Screenshots

| Buddy-Hilfe & Serie | Schnellerfassung | Tagebuch & Kalender | Optionen & Sprache |
| :---: | :---: | :---: | :---: |
| ![Heute – Buddy-Hilfe und Serie](screenshots/de/01_heute_buddy.png) | ![Heute – Schnellerfassung](screenshots/de/02_heute_erfassung.png) | ![Tagebuch – Monatskalender](screenshots/de/03_tagebuch_kalender.png) | ![Optionen und Sprache](screenshots/de/04_optionen.png) |

## Funktionen

- **Ein-Tipp-Buddy-Anrufknopf:** Großer tiefblauer Knopf *„No-Drink Buddy anrufen“* ruft sofort deinen `#1 Haupt-Buddy` an, wenn der Drang zu trinken entsteht.
- **Einfache Weiterschaltung bei mehreren Buddies:** Geht Buddy `#1` nicht ran und du kehrst in die App zurück, bietet eine Nachfrage-Karte direkt den Anruf an Buddy `#2` oder eine Nachricht an alle. Die Reihenfolge lässt sich jederzeit per `↑` / `↓` tauschen.
- **Nachricht an alle Buddies:** Öffnet deine SMS-App vorbefüllt mit allen Buddies und anpassbarer Hilfenachricht – oder teilt den Text über eine beliebige andere App (z. B. Signal, WhatsApp, Threema).
- **Minimalistische Gamifikation:** Ruhige Anzeige der aktuellen alkoholfreien Serie, erreichte Ziele (*„Geschafft: 2 Wochen ohne Alkohol“*), Fortschrittsbalken zum nächsten Ziel, **Längste Serie**, **Letzte 30 Tage** und **Buddy kontaktiert**.
- **Auswählbare 7-Tage-Leiste & Schnellerfassung:** Ein Tipp auf einen der letzten 7 Tage wählt diesen direkt zum Nachtragen aus. Große 2×2-Buttons für **Bier**, **Wein** und **Spirituosen** (Standard `+10`, `+50`, `+200`, `+500 ml`), in Anzahl (1–8) und Mengen frei anpassbar, inkl. **Rückgängig**.
- **Monatskalender & Tagebuch:** Farbig markierter Kalender (**Grün** = *Alkoholfrei*, **Terrakotta** = *Getrunken*) mit Klick-Scroll direkt in die chronologische Tagesliste, 30-Tage-Übersicht und 7-Tage-Reinalkohol-Schätzung (`g`) mit ausgeschriebenem Vorwochen-Vergleich.
- **Tägliche Erinnerung:** Optional aktivierbare freundliche Benachrichtigung zur Wunschzeit (Standard `20:00 Uhr`), inkl. automatischer Wiederplanung nach Smartphone-Neustart.
- **CSV-Export & -Import:** Komplettes Tagebuch als UTF-8-CSV exportierbar und ohne Duplikate (DE / EN / FR kompatibel) wieder importierbar.
- **Brillenfreundlich, mehrsprachig & Dunkelmodus:** Verfügbar auf **Deutsch**, **Englisch** und **Französisch** (automatisch nach Systemsprache oder direkt in den Optionen wählbar), skaliert automatisch mit der **Android-System-Schriftgröße** und unterstützt Hell- & Dunkelmodus.

## Installation

Voraussetzung: **Android 8.0 (API 26)** oder neuer.

1. Lade die aktuelle APK über den Download-Link oben herunter ([`No-Drink-Buddy-v1.5.0.apk`](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk)).
2. Öffne die heruntergeladene Datei auf deinem Android-Smartphone (z. B. über die Benachrichtigungsleiste oder die *Downloads*-App).
3. Erlaube beim ersten Mal – falls Android danach fragt – in den Einstellungen einmalig **„Installation aus dieser Quelle zulassen“**.
4. Tippe auf **Installieren** – und lege unter **Optionen → 1. No-Drink Buddies & Hilfe** mindestens einen Buddy an.

> **Updates:** Alle offiziellen APKs werden mit demselben Release-Keystore signiert. Neuere Versionen kannst du einfach direkt über die bestehende App installieren – alle Einträge und Buddies bleiben dabei erhalten.
>
> **Hinweis zu SMS (Android 13+):** Android blockiert bei privat installierten APKs standardmäßig stillen SMS-Versand im Hintergrund. Deshalb öffnet No-Drink Buddy einfach deine gewohnte SMS-App vorbefüllt mit allen Empfängern & Text – oder teilt den Text mit einer anderen App. Optional lässt sich der Direktversand in den Android App-Infos unter *„Eingeschränkte Einstellungen zulassen“* freischalten.

## Berechtigungen

| Berechtigung | Zweck | Pflicht? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Nicht vorhanden** – die App kann technisch keine Netzwerkverbindungen aufbauen. | Nie |
| `CALL_PHONE` | Direkter Anruf über *„No-Drink Buddy anrufen“* (sonst öffnet sich das vorausgefüllte Wählfeld). | Optional |
| `SEND_SMS` | Nur bei optional aktiviertem Direktversand (Standard nutzt SMS-App oder Teilen-Menü). | Optional |
| `POST_NOTIFICATIONS` | Anzeige der optionalen täglichen Erinnerung (ab Android 13). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Stellt die geplante tägliche Erinnerung nach einem Neustart wieder her. | Automatisch |

## Selbst bauen

Voraussetzungen: JDK 17+ (empfohlen JDK 21) und Android SDK (API 35, Build-Tools `35.0.0`). Keine Drittanbieter-Bibliotheken.

```bash
mkdir -p signing
keytool -genkeypair -v \
  -keystore signing/no-drink-buddy-release.jks \
  -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
  -alias nodrinkbuddy

NDB_STORE_PASS="<dein-passwort>" ./build_apk.sh
```

## Lizenz

Dieses Projekt steht unter der [MIT-Lizenz](../LICENSE).

> **Medizinischer Hinweis:** No-Drink Buddy ist ein privates Selbsthilfe- und Tagebuch-Werkzeug und ersetzt keine ärztliche, psychologische oder therapeutische Beratung bzw. Behandlung. Bei akutem Hilfebedarf wende dich bitte an ärztliche Hilfe oder die Sucht- & Drogen-Hotline (**01806 313031**) bzw. TelefonSeelsorge (**0800 111 0 111** / **0800 111 0 222**).

## Hinweis zur KI-Nutzung

Diese App wurde mit Unterstützung von **Google Antigravity (Gemini)** entwickelt.
