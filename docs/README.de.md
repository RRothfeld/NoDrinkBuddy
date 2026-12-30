<div align="center">

<img src="logo.png" alt="No-Drink Buddy Logo" width="112" />

# No-Drink Buddy

[English](../README.md) · **Deutsch** · [Français](README.fr.md)

**Alkoholfreie Tage ruhig im Blick behalten – und im kritischen Moment mit einem Tipp Hilfe rufen.**

Eine schlanke, kontrastreiche, senioren- und brillenfreundliche Android-App zum Erfassen und Verringern des eigenen Alkoholkonsums – **kostenlos, ohne Werbung, 100 % offline, mehrsprachig (DE / EN / FR) & Open Source (FOSS)**.

[![Lizenz: MIT](https://img.shields.io/badge/Lizenz-MIT_(FOSS)-175C45?style=for-the-badge)](../LICENSE)
[![Werbung & Tracking: Keine](https://img.shields.io/badge/Werbung_%26_Tracking-Keine_(100%25_Offline)-1B4978?style=for-the-badge)](#datenschutz--open-source)
[![Sprachen: DE | EN | FR](https://img.shields.io/badge/Sprachen-DE_%7C_EN_%7C_FR-175C45?style=for-the-badge)](#funktionen-im-überblick)
[![Android: 8.0+](https://img.shields.io/badge/Android-8.0%2B_(API_26%E2%80%9335)-36433C?style=for-the-badge)](#installation-in-3-schritten)
[![Aktuelles Release](https://img.shields.io/badge/Release-v1.5.0-1B4978?style=for-the-badge)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)

---

### ⬇️ Aktuelle Android-APK herunterladen

<h2><a href="https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk">📥 No-Drink-Buddy-v1.5.0.apk herunterladen</a></h2>

<sub>
  <strong>Version 1.5.0</strong> &nbsp;·&nbsp; Android 8.0 – 15+ &nbsp;·&nbsp; ca. 110 KB &nbsp;·&nbsp; Signierte APK (v2/v3) &nbsp;·&nbsp; <a href="https://github.com/RRothfeld/NoDrinkBuddy/releases/latest">GitHub Releases</a> &nbsp;·&nbsp; Direktdatei: <a href="../dist/No-Drink-Buddy-v1.5.0.apk?raw=true"><code>dist/No-Drink-Buddy-v1.5.0.apk</code></a>
</sub>

</div>

---

## Datenschutz & Open Source

No-Drink Buddy wurde bewusst so entwickelt, dass sensible Gesundheits- und Tagebuchdaten **ausschließlich auf deinem eigenen Smartphone** bleiben:

- **100 % kostenlos & Open Source ([MIT-Lizenz](../LICENSE)):** Vollständig offener Quellcode – keine Paywall, keine Abos, keine In-App-Käufe.
- **Keine Werbung, kein Tracking, kein Konto:** Keine Werbenetzwerke, keine Analytics, keine Telemetrie, keine Cloud.
- **Technisch garantiert 100 % offline:** Die App fordert im [`AndroidManifest.xml`](../AndroidManifest.xml) **nicht einmal die `INTERNET`-Berechtigung** an. Android verhindert Netzwerkzugriffe direkt auf Betriebssystemebene.
- **Keine Drittanbieter-Bibliotheken:** Reines natives Android SDK (`~110 KB` APK) – leicht überprüfbar und selbst kompilierbar.

---

## Beispiel-Screenshots

<table>
  <tr>
    <td align="center" width="25%">
      <img src="screenshots/de/01_heute_buddy.png" alt="Heute – Buddy-Notfallknopf und Serie" width="210" /><br/>
      <strong>1. Buddy-Hilfe &amp; Serie</strong><br/>
      <sub>Großer Anrufknopf, 7-Tage-Leiste &amp; Meilensteine</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/de/02_heute_erfassung.png" alt="Heute – Schnellerfassung" width="210" /><br/>
      <strong>2. Schnellerfassung</strong><br/>
      <sub>Große 2×2-Mengen-Buttons, frei anpassbar</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/de/03_tagebuch_kalender.png" alt="Tagebuch – Monatskalender und Auswertung" width="210" /><br/>
      <strong>3. Tagebuch &amp; Kalender</strong><br/>
      <sub>Monatsübersicht, Reinalkohol &amp; Tagesliste</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/de/04_optionen.png" alt="Optionen – 5 aufklappbare Kategorien" width="210" /><br/>
      <strong>4. Optionen &amp; Sprache</strong><br/>
      <sub>5 Kategorien, Buddy-Reihenfolge, DE/EN/FR &amp; CSV</sub>
    </td>
  </tr>
</table>

<sub>*Hinweis: Die Screenshots zeigen fiktive Beispieldaten (Namen, Nummern und Tagebucheinträge).*</sub>

---

## Installation in 3 Schritten

Benötigt **Android 8.0 (API 26)** oder neuer.

1. **APK herunterladen:** Lade die aktuelle [**`No-Drink-Buddy-v1.5.0.apk`**](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk) direkt auf dein Android-Smartphone herunter.
2. **Installieren:** Öffne die heruntergeladene Datei und erlaube Android einmalig **„Aus dieser Quelle installieren“** für deinen Browser oder Dateimanager.
3. **Einrichten:** Öffne die App, gehe auf **Optionen → 1. No-Drink Buddies & Hilfe**, füge eine oder mehrere Vertrauenspersonen hinzu (manuell oder aus den Kontakten) und erlaube bei Bedarf die Telefon-Berechtigung.

> **Updates ohne Datenverlust:** Alle offiziellen Releases sind mit demselben Signierschlüssel signiert. Eine neuere APK kann einfach über die bestehende Version installiert werden – alle Einträge und Buddies bleiben erhalten.
>
> **Hinweis zu SMS (Android 13+):** Android blockiert bei privat installierten APKs standardmäßig den stillen SMS-Versand im Hintergrund. Deshalb öffnet No-Drink Buddy einfach deine gewohnte SMS-App mit allen Buddies und vorbefülltem Text – oder teilt den Text über **„Text mit anderer App teilen“** an jeden beliebigen Messenger. Optional lässt sich der Direktversand in den Android App-Infos über *„Eingeschränkte Einstellungen zulassen“* freischalten.

---

## Funktionen im Überblick

### Startseite (`Heute`)
- **Großer tiefblauer „No-Drink Buddy anrufen“-Knopf:** Ruft sofort deinen `#1 Haupt-Buddy` an, wenn der Drang zu trinken entsteht.
- **Einfache Weiterschaltung bei mehreren Buddies:** Geht Buddy `#1` nicht ran und du kehrst in die App zurück, erscheint automatisch eine klare Nachfrage (*„[Name] nicht erreicht?“*) zum Weiterrufen an Buddy `#2` oder zum Senden einer Hilfenachricht.
- **Nachricht an alle Buddies:** Vorbefüllte SMS-App oder Teilen über beliebige Messenger (z. B. Signal, WhatsApp, Threema).
- **Ruhige, minimalistische Gamifikation:** Aktuelle alkoholfreie Serie, erreichte Ziele (*„Geschafft: 2 Wochen ohne Alkohol“*), Fortschrittsbalken zum nächsten Ziel, **Längste Serie**, **Letzte 30 Tage** und **Buddy kontaktiert**.
- **Auswählbare 7-Tage-Leiste & Schnellerfassung:** Ein Tipp auf einen der letzten 7 Tage wählt diesen direkt zum Nachtragen aus. Große 2-spaltige Mengen-Buttons für **Bier**, **Wein** und **Spirituosen** (Standard: `+10`, `+50`, `+200`, `+500 ml`), Datumswechsel und **Rückgängig**.

### Tagebuch (`Tagebuch`)
- **Monatskalender-Übersicht:** Alle Tage farbig markiert (**Grün** = *Alkoholfrei*, **Terrakotta** = *Getrunken*). Ein Tipp auf einen Tag scrollt direkt zu diesem Tag in der Tagesliste darunter.
- **30-Tage- & 7-Tage-Auswertung:** Alkoholfreie Tage der letzten 30 Tage sowie geschätzter **Reinalkohol in Gramm** der letzten 7 Tage inkl. ausgeschriebenem Vergleich zur Vorwoche.
- **Chronologische Tagesliste:** Alkoholfreie Tage klar markiert, Tage mit Einträgen aufklappbar inkl. Uhrzeit, Einzelmengen und Löschfunktion mit Bestätigung.

### Optionen (`Optionen` – 5 aufklappbare Kategorien)
1. **No-Drink Buddies & Hilfe:** Buddies manuell oder aus Kontakten hinzufügen, Reihenfolge per `↑` / `↓` einfach tauschen, Hilfenachricht anpassen.
2. **Getränke & Mengen-Buttons:** Anzahl (1–8) und Milliliter-Werte der Schnell-Buttons je Alkoholart sowie Standard-Alkoholgehalt (`% Vol.`) frei konfigurieren.
3. **Erinnerungen:** Optionale tägliche Benachrichtigung zur Wunschzeit (Standard `20:00 Uhr`), inkl. automatischer Wiederplanung nach Smartphone-Neustart.
4. **Datensicherung (CSV):** Komplettes Tagebuch als UTF-8-CSV (Excel-/LibreOffice-kompatibel) exportieren und CSV-Backups (DE/EN/FR) mit automatischem Duplikat-Schutz wieder importieren.
5. **Darstellung, Sprache & Berechtigungen:** Einfache Sprachauswahl direkt in der App (**System**, **English**, **Deutsch**, **Français**), automatische Übernahme der **Android-System-Schriftgröße**, Hell- & Dunkelmodus sowie Direktlinks zu Display- und App-Berechtigungen.

---

## Berechtigungen transparent erklärt

| Berechtigung | Zweck | Pflicht? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Nicht vorhanden** – die App kann technisch keine Netzwerkverbindungen aufbauen. | ❌ Nie |
| `CALL_PHONE` | Direkter Anruf beim Tippen auf *„No-Drink Buddy anrufen“* (ohne Berechtigung öffnet sich das normale Wählfeld vorausgefüllt). | Optional |
| `SEND_SMS` | Nur nötig, falls optional der direkte SMS-Versand ohne SMS-App aktiviert wird (Standard nutzt die SMS-App oder Teilen-Menü ohne diese Berechtigung). | Optional |
| `POST_NOTIFICATIONS` | Anzeige der optionalen täglichen Erinnerung (ab Android 13). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Stellt die geplante tägliche Erinnerung nach einem Smartphone-Neustart wieder her. | Automatisch |

---

## Selbst bauen

No-Drink Buddy baut direkt mit dem nativen **Android SDK 35** (`minSdk 26`, `targetSdk 35`, Java 11 Bytecode, ohne Drittanbieter-Bibliotheken).

Voraussetzungen: **JDK 17/21** sowie das **Android SDK** (`ANDROID_HOME`, Build-Tools `35.0.0`, Platform `android-35`).

1. Einmalig eigenen Signierschlüssel anlegen (durch `.gitignore` ausgeschlossen):
   ```bash
   mkdir -p signing
   keytool -genkeypair -v \
     -keystore signing/no-drink-buddy-release.jks \
     -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
     -alias nodrinkbuddy
   ```
2. Alle 11 Unit-Tests ausführen und signierte Release-APK erstellen:
   ```bash
   NDB_STORE_PASS="<dein-passwort>" ./build_apk.sh
   ```
   Offizielle Releases werden zudem automatisch über [`.github/workflows/build-apk.yml`](../.github/workflows/build-apk.yml) getestet, signiert und veröffentlicht.

---

## Versionsverlauf

Historische APKs liegen im Ordner [`dist/`](../dist/).

- **v1.5.0:** Mehrsprachigkeit (**Deutsch**, **Englisch**, **Französisch**) für App, Benachrichtigungen, Datums-/Zahlenformate & CSV-Import; einfache Sprachauswahl in den Optionen; automatisierte GitHub-Actions-Release-Pipeline.
- **v1.4.2:** Tiefblaue Farbpalette (`#1B4978` / `#82B6EE`) für den Buddy-Anrufknopf und Buddy-Elemente zur klaren Trennung von Alkoholfrei (Grün) und Getrunken (Terrakotta).
- **v1.4.1:** Kollisionsfreies Serien-Layout auf `Heute`.
- **v1.4.0:** Text- & Verständlichkeits-Überarbeitung (eindeutige Meilensteine, entschlackte Startseite, Gramm Reinalkohol & Vorwochen-Vergleich im Tagebuch).
- **v1.3.0:** Anpassbare Mengen-Buttons je Alkoholart, 5 aufklappbare Options-Kategorien, Monatskalender mit Klick-Scroll, gefülltes Silhouetten-Logo mit Herz-Leerraum.
- **v1.2.0:** Vereinfachtes App-Logo, optionale Tages-Erinnerung mit Neustart-Wiederplanung, volle Unterstützung der Android-System-Schriftgröße.
- **v1.1.0:** Auswählbare 7-Tage-Leiste, CSV-Import mit Duplikat-Schutz, zentrierte Menüleiste, seniorenfreundliches 2×2-Raster, Android-13+-sicherer SMS-/Teilen-Workflow.
- **v1.0.0:** Erstversion – Tagebuch, CSV-Export, Hybrid-Buddy-Anrufknopf, minimalistische Gamifikation & manuelle Buddy-Reihenfolge.

---

## Hinweis & Lizenz

> **Medizinischer Hinweis:** No-Drink Buddy ist ein privates Selbsthilfe- und Tagebuch-Werkzeug und ersetzt keine ärztliche, psychologische oder therapeutische Beratung bzw. Behandlung. Bei akutem Hilfebedarf wende dich bitte an ärztliche Hilfe oder die bundesweite Sucht- & Drogen-Hotline (**01806 313031**) bzw. TelefonSeelsorge (**0800 111 0 111** / **0800 111 0 222**).

Veröffentlicht unter der **[MIT-Lizenz](../LICENSE)**.

---

## Hinweis zur KI-Nutzung

Diese App wurde mit Unterstützung von Google Antigravity (Gemini) entwickelt.
