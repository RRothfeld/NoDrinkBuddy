<div align="center">

<img src="docs/logo.png" alt="No-Drink Buddy Logo" width="112" />

# No-Drink Buddy

**Alkoholfreie Tage im Blick behalten – und im kritischen Moment mit einem Tipp Hilfe rufen.**

Eine schlanke, senioren- und brillenfreundliche Android-App zum Erfassen und Verringern des eigenen Alkoholkonsums – **100 % offline, ohne Werbung, ohne Tracking, kostenlos & Open Source (FOSS)**.

[![Lizenz: MIT](https://img.shields.io/badge/Lizenz-MIT_(FOSS)-175C45?style=for-the-badge)](LICENSE)
[![Werbung: Keine](https://img.shields.io/badge/Werbung-Keine-175C45?style=for-the-badge)](#datenschutz--open-source)
[![Tracking: 0 % · Offline](https://img.shields.io/badge/Tracking-Keines_(100%25_Offline)-1B4978?style=for-the-badge)](#datenschutz--open-source)
[![Android: 8.0+](https://img.shields.io/badge/Android-8.0%2B_(API_26%E2%80%9335)-36433C?style=for-the-badge)](#installation-in-3-schritten)
[![Größe: ~70 KB](https://img.shields.io/badge/APK--Gr%C3%B6%C3%9Fe-~70_KB-36433C?style=for-the-badge)](#download-aktuelle-version)

---

### ⬇️ Download (Aktuelle Version)

<h2><a href="dist/No-Drink-Buddy-v1.4.2.apk?raw=true">📥 No-Drink-Buddy-v1.4.2.apk herunterladen</a></h2>

<sub>
  <strong>Version 1.4.2</strong> &nbsp;·&nbsp; Android 8.0 bis 15+ &nbsp;·&nbsp; ca. 70 KB &nbsp;·&nbsp; Direkt installierbar (signiert, v2/v3)<br/>
  <code>SHA-256: 7c3289a56e49971458d33ec1105a5e1202db488e6879e48bbfa114f45aaf6447</code>
</sub>

</div>

---

## Datenschutz & Open Source

No-Drink Buddy wurde bewusst so entwickelt, dass sensible Gesundheits- und Tagebuchdaten **ausschließlich auf deinem eigenen Smartphone** bleiben:

- **Kostenlos & FOSS ([MIT-Lizenz](LICENSE)):** Vollständig offener Quellcode, keine Paywall, keine In-App-Käufe, keine versteckten Einschränkungen.
- **Keine Werbung & kein Tracking:** Keine Werbenetzwerke, keine Analytics, keine Telemetrie, kein Benutzerkonto, keine Cloud.
- **Technisch garantiert 100 % offline:** Die App besitzt im [`AndroidManifest.xml`](AndroidManifest.xml) **keine `INTERNET`-Berechtigung**. Android verhindert dadurch auf Betriebssystemebene, dass die App überhaupt Daten über das Internet senden oder empfangen kann.
- **Keine Drittanbieter-Bibliotheken:** Reines natives Android SDK (`~70 KB` kleine APK) – leicht überprüfbar und ohne externe Abhängigkeiten.

---

## Beispiel-Screenshots

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/screenshots/01-heute-buddy.png" alt="Heute – Buddy-Notfallknopf und Serie" width="210" /><br/>
      <strong>1. Buddy-Hilfe &amp; Serie</strong><br/>
      <sub>Großer Anrufknopf, 7-Tage-Leiste &amp; Meilensteine</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/02-heute-erfassung.png" alt="Heute – Schnellerfassung" width="210" /><br/>
      <strong>2. Schnellerfassung</strong><br/>
      <sub>Große 2×2-Mengen-Buttons, frei anpassbar</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/03-tagebuch-kalender.png" alt="Tagebuch – Monatskalender und Auswertung" width="210" /><br/>
      <strong>3. Tagebuch &amp; Kalender</strong><br/>
      <sub>Monatsübersicht, Reinalkohol &amp; Tagesliste</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/04-optionen.png" alt="Optionen – 5 aufklappbare Kategorien" width="210" /><br/>
      <strong>4. Optionen &amp; Buddies</strong><br/>
      <sub>5 Kategorien, Buddy-Reihenfolge &amp; CSV</sub>
    </td>
  </tr>
</table>

<sub>*Hinweis: Die Screenshots zeigen fiktive Beispieldaten (Namen, Nummern und Tagebucheinträge).*</sub>

---

## Installation in 3 Schritten

1. **APK herunterladen:** Lade die aktuelle Datei [**`No-Drink-Buddy-v1.4.2.apk`**](dist/No-Drink-Buddy-v1.4.2.apk?raw=true) direkt auf dein Android-Smartphone herunter.
2. **Installieren:** Tippe die heruntergeladene Datei an und erlaube Android einmalig **„Aus dieser Quelle installieren“** (Installation außerhalb des Play Stores).
3. **Einrichten:** Öffne die App, gehe auf **Optionen → 1. No-Drink Buddies & Hilfe**, füge eine oder mehrere Vertrauenspersonen hinzu (manuell oder aus den Kontakten) und erlaube bei Bedarf die Telefon-Berechtigung.

> **Updates ohne Datenverlust:** Alle Releases unter [`dist/`](dist/) sind mit demselben Release-Schlüssel signiert. Eine neuere APK kann einfach über die bestehende Version installiert werden – alle Einträge und Buddies bleiben erhalten.
>
> **Hinweis zu SMS (Android 13+):** Android blockiert bei privat installierten APKs standardmäßig den direkten SMS-Versand im Hintergrund. Deshalb öffnet No-Drink Buddy einfach deine gewohnte SMS-App mit allen Buddies und vorbefülltem Text – oder teilt den Text über **„Text mit anderer App teilen“** an jeden beliebigen Messenger. Optional lässt sich der Direktversand in den Android App-Infos unter *„Eingeschränkte Einstellungen zulassen“* freischalten.

---

## Funktionen im Überblick

### Startseite (`Heute`)
- **Großer tiefblauer „No-Drink Buddy anrufen“-Knopf:** Ruft sofort deinen Haupt-Buddy (`#1`) an, wenn der Drang zu trinken entsteht.
- **Einfache Weiterschaltung bei mehreren Buddies:** Geht Buddy `#1` nicht ran und du kehrst in die App zurück, erscheint automatisch eine klare Nachfrage (*„[Name] nicht erreicht?“*) zum Weiterrufen an Buddy `#2` oder zum Senden einer Hilfenachricht.
- **Nachricht an alle Buddies:** Vorbefüllte SMS-App oder Teilen über beliebige Messenger (z. B. Signal, WhatsApp, Threema).
- **Ruhige, motivierende Fortschrittsanzeige:** Aktuelle alkoholfreie Serie, erreichte Ziele (*„Geschafft: 2 Wochen ohne Alkohol“*), Fortschrittsbalken zum nächsten Ziel, **Längste Serie**, **Letzte 30 Tage** und **Buddy kontaktiert**.
- **Auswählbare 7-Tage-Leiste & Schnellerfassung:** Ein Tipp auf einen der letzten 7 Tage wählt diesen direkt zum Nachtragen aus. Große 2-spaltige Mengen-Buttons für **Bier**, **Wein** und **Spirituosen** (Standard: `+10`, `+50`, `+200`, `+500 ml`), Datumswechsel und **Rückgängig**-Funktion.

### Tagebuch (`Tagebuch`)
- **Monatskalender-Übersicht:** Alle Tage farbig markiert (**Grün** = *Alkoholfrei*, **Terrakotta** = *Getrunken*). Ein Tipp auf einen Tag scrollt direkt zu diesem Tag in der Liste darunter.
- **30-Tage- & 7-Tage-Auswertung:** Alkoholfreie Tage der letzten 30 Tage sowie geschätzter **Reinalkohol in Gramm** der letzten 7 Tage inkl. ausgeschriebenem Vergleich zur Vorwoche.
- **Chronologische Tagesliste:** Alkoholfreie Tage klar markiert, Tage mit Einträgen aufklappbar inkl. Uhrzeit, Einzelmengen und Löschfunktion mit Bestätigung.

### Optionen (`Optionen` – 5 aufklappbare Kategorien)
1. **No-Drink Buddies & Hilfe:** Buddies anlegen/aus Kontakten wählen, Reihenfolge einfach mit `↑` / `↓` tauschen, Hilfenachricht anpassen.
2. **Getränke & Mengen-Buttons:** Anzahl (1–8) und Milliliter-Werte der Schnell-Buttons je Alkoholart sowie Standard-Alkoholgehalt (`% Vol.`) frei konfigurieren.
3. **Erinnerungen:** Optionale tägliche Benachrichtigung zur Wunschzeit (Standard `20:00 Uhr`), inkl. automatischer Wiederplanung nach Smartphone-Neustart.
4. **Datensicherung (CSV):** Komplettes Tagebuch als UTF-8-CSV (Excel-/LibreOffice-kompatibel mit `;`) exportieren und mit automatischem Duplikat-Schutz wieder importieren.
5. **Darstellung & Berechtigungen:** Übernimmt automatisch die **Android-System-Schriftgröße** (ideal für große Schrift/Brille), unterstützt Hell- & Dunkelmodus und verlinkt direkt zu Display- und App-Berechtigungen.

---

## Berechtigungen transparent erklärt

| Berechtigung | Zweck | Pflicht? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Nicht vorhanden** – die App kann technisch keine Netzwerkverbindungen aufbauen. | ❌ Nie |
| `CALL_PHONE` | Direkter Anruf beim Tippen auf *„No-Drink Buddy anrufen“* (ohne Berechtigung öffnet sich das normale Wählfeld mit vorausgefüllter Nummer). | Optional |
| `SEND_SMS` | Nur nötig, falls optional der direkte SMS-Versand ohne SMS-App aktiviert wird (Standard nutzt die SMS-App oder Teilen-Menü ohne diese Berechtigung). | Optional |
| `POST_NOTIFICATIONS` | Anzeige der optionalen täglichen Erinnerung (ab Android 13). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Stellt die geplante tägliche Erinnerung nach einem Smartphone-Neustart wieder her. | Automatisch |

---

## Projektstruktur & Selbst bauen

Die App nutzt direkt das native **Android SDK 35** (`minSdk 26`, `targetSdk 35`, Java 11 Bytecode, SQLite, native Views, VectorDrawables) – ganz ohne Gradle-Downloads oder Drittanbieter-Bibliotheken:

- [`AndroidManifest.xml`](AndroidManifest.xml) – Aktivitäten, Berechtigungen & `ReminderReceiver`
- [`src/main/java/de/nodrinkbuddy/app/`](src/main/java/de/nodrinkbuddy/app/) – `MainActivity`, `ReminderReceiver`, `data/` (SQLite, CSV Export/Import), `domain/` (Statistiken, Serien, Kalender, Erinnerungen), `ui/` (Telefonie, Benachrichtigungen, Design-Helfer)
- [`src/test/java/de/nodrinkbuddy/app/DomainTests.java`](src/test/java/de/nodrinkbuddy/app/DomainTests.java) – 10 JVM-Unit-Tests für Kernlogik & CSV-Roundtrip
- [`res/`](res/) – Hell- & Dunkelmodus-Farbpaletten, Vektor-Icons & Adaptive App-Logo
- [`build_apk.sh`](build_apk.sh) – Reproduzierbares Test-, Build-, `zipalign`- und Signier-Skript (`aapt2`, `javac`, `d8`, `zipalign`, `apksigner`)

### Eigene APK kompilieren

Voraussetzungen: **JDK 17/21** sowie das **Android SDK** (`ANDROID_HOME`, Build-Tools `35.0.0`, Platform `android-35`).

1. Einmalig eigenen Signierschlüssel anlegen (nicht im Repository enthalten):
   ```bash
   mkdir -p signing
   keytool -genkeypair -v \
     -keystore signing/no-drink-buddy-release.jks \
     -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
     -alias nodrinkbuddy
   ```
2. Unit-Tests ausführen und signierte Release-APK erstellen:
   ```bash
   NDB_STORE_PASS="<dein-passwort>" ./build_apk.sh
   ```
   Die fertige APK liegt anschließend unter `dist/No-Drink-Buddy-v1.4.2.apk`.

---

## Versionsverlauf

Alle historischen APKs liegen ebenfalls im Ordner [`dist/`](dist/).

- **v1.4.2:** Tiefblaue Farbpalette (`#1B4978` / `#82B6EE`) gezielt für den Buddy-Anrufknopf und alle Buddy-Elemente zur klaren visuellen Trennung von Alkoholfrei (Grün) und Getrunken (Terrakotta).
- **v1.4.1:** Kollisionsfreies Serien-Layout auf `Heute` (ruhiger Kopfbereich + 3-Zeilen-Übersicht für *Längste Serie*, *Letzte 30 Tage* und *Buddy kontaktiert*).
- **v1.4.0:** Umfassende Text- & Verständlichkeits-Überarbeitung (eindeutige Meilensteine, entschlackte Startseite mit reinen `ml`-Angaben, Gramm Reinalkohol & ausgeschriebener Vorwochen-Vergleich im Tagebuch).
- **v1.3.0:** Anpassbare Mengen-Buttons je Alkoholart (Menge & Anzahl), 5 aufklappbare Options-Kategorien inkl. CSV-Datensicherung, Monatskalender im Tagebuch mit Klick-Scroll, überarbeitetes Silhouetten-Logo mit Herz-Leerraum.
- **v1.2.0:** Vereinfachtes App-Logo, optionale Tages-Erinnerung mit Uhrzeit-Auswahl & Neustart-Wiederplanung, optimierte Unterstützung großer Android-System-Schriftgrößen.
- **v1.1.0:** Auswählbare 7-Tage-Leiste, CSV-Import mit Duplikat-Schutz, zentrierte Menüleiste, seniorenfreundliches 2×2-Raster & Android-13+-sicherer SMS-/Messenger-Workflow.
- **v1.0.0:** Erstversion – Tagebuch, CSV-Export, Hybrid-Buddy-Anrufknopf, minimalistische Gamifikation & manuelle Buddy-Reihenfolge.

---

## Hinweis & Lizenz

> **Medizinischer Hinweis:** No-Drink Buddy ist ein privates Selbsthilfe- und Tagebuch-Werkzeug und ersetzt keine ärztliche, psychologische oder therapeutische Beratung bzw. Behandlung. Bei akutem Hilfebedarf wende dich bitte an ärztliche Hilfe oder die bundesweite Sucht- & Drogen-Hotline (**01806 313031**) bzw. TelefonSeelsorge (**0800 111 0 111** / **0800 111 0 222**).

Veröffentlicht unter der **[MIT-Lizenz](LICENSE)**.

---

## Hinweis zur KI-Nutzung

Diese App wurde mit Unterstützung von Google Antigravity (Gemini) entwickelt.
