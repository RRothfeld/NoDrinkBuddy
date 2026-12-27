# No-Drink Buddy

Eine schlanke, komplett offline-fähige, private Android-App (ohne Server, ohne Tracker, ohne Play Store), die dabei hilft, den eigenen Alkoholkonsum zu erfassen, alkoholfreie Tage motivierend sichtbar zu machen und im kritischen Moment mit einem Tipp einen **No-Drink Buddy** zu erreichen.

Die Oberfläche ist bewusst kontrastreich, aufgeräumt und senioren-/brillenfreundlich gestaltet und skaliert automatisch mit der **Android-System-Schriftgröße**.

---

## Fertige APKs (direkt installierbar & privat teilbar)

Alle signierten Release-APKs liegen im Ordner [`dist/`](dist/) (Android 8.0 bis Android 15+, API 26–35, signiert mit APK Signature Scheme v2 & v3, `zipalign`-geprüft):

- **Aktuelle Version:** [`dist/No-Drink-Buddy-v1.4.2.apk`](dist/No-Drink-Buddy-v1.4.2.apk) *(empfohlen)*
- Ältere Stände (`v1.0.0` bis `v1.4.1`) liegen zur Nachvollziehbarkeit ebenfalls unter `dist/`. Da alle Versionen mit demselben privaten Keystore signiert wurden, lassen sich neuere APKs direkt über bestehende Installationen updaten, ohne Daten zu verlieren.

### Installation auf Android
1. [`No-Drink-Buddy-v1.4.2.apk`](dist/No-Drink-Buddy-v1.4.2.apk) auf das Android-Smartphone übertragen (z. B. per USB, Quick Share, E-Mail oder Messenger).
2. Die Datei antippen und einmalig **„Aus dieser Quelle installieren“** erlauben.
3. In der App unter **Optionen → 1. No-Drink Buddies & Hilfe** mindestens einen Buddy anlegen (selbst eingeben oder direkt aus den Kontakten wählen) und die Telefon-Berechtigung aktivieren.

---

## Hauptfunktionen

### 1. Startseite (`Heute`)
- **Großer tiefblauer „No-Drink Buddy anrufen“-Knopf:** Ruft sofort **Buddy #1 (Haupt-Buddy)** an (`CALL_PHONE`, mit Fallback auf das Wählfeld).
- **Hybrid-Weiterschaltung ohne automatische Rotation:** Kehrt man nach einem nicht angenommenen Anruf in die App zurück, erscheint direkt eine tiefblaue Nachfrage-Karte (*„[Name] nicht erreicht?“*) mit **„Weiter: [Buddy #2] anrufen“** und **„Nachricht senden“**.
- **Nachricht an alle Buddies:** Öffnet entweder direkt die vorbefüllte SMS-App (funktioniert auf Android 13+ ohne eingeschränkte Sonderberechtigung; optional auch Direktversand nach Freischaltung) oder teilt den Text über **„Text mit anderer App teilen“** mit einer beliebigen installierten App.
- **Minimalistische Gamifikation:**
  - Ruhige Anzeige der aktuellen alkoholfreien Serie (`X Tage alkoholfrei`), erreichte Stufen (*„Geschafft: 2 Wochen ohne Alkohol“*) und Fortschrittsbalken zum nächsten Ziel.
  - **Auswählbare 7-Tage-Leiste:** Ein Tipp auf einen der letzten 7 Tage wählt diesen Tag direkt unten zum Eintragen aus.
  - Übersichtliche 3-Zeilen-Zusammenfassung (**Längste Serie**, **Letzte 30 Tage**, **Buddy kontaktiert**).
- **Schnellerfassung (voreingestellt auf Heute):** Große 2-spaltige Mengen-Buttons für **Bier**, **Wein** und **Spirituosen** (Standard: `+10 ml`, `+50 ml`, `+200 ml`, `+500 ml` – in den Optionen frei anpassbar), Datumswechsel per `<` / `>` oder Kalender sowie **Rückgängig**-Funktion.

### 2. Tagebuch (`Tagebuch`)
- **Monatskalender-Übersicht:** Alle getrackten Tage farbig markiert (**Grün** = *Alkoholfrei*, **Terrakotta** = *Getrunken*). Ein Tipp auf einen markierten Tag scrollt direkt zum entsprechenden Tag in der Tagesliste darunter.
- **30-Tage- & 7-Tage-Auswertung:** Zeigt alkoholfreie Tage der letzten 30 Tage sowie den geschätzten **Reinalkohol in Gramm** der letzten 7 Tage inklusive ausgeschriebenem Vergleich zur Vorwoche (*„… % weniger / mehr als in der Vorwoche“*).
- **Chronologische Tagesliste:** Alkoholfreie Tage hervorgehoben, Tage mit Einträgen aufklappbar inkl. Uhrzeit, Einzelmengen und Löschfunktion mit Sicherheitsabfrage.

### 3. Optionen (`Optionen` – 5 aufklappbare Kategorien)
1. **No-Drink Buddies & Hilfe:** Buddies selbst eingeben oder aus Kontakten wählen, Priorität per `↑` / `↓` einfach tauschen, Hilfenachricht anpassen.
2. **Getränke & Mengen-Buttons:** Mengen (`ml`) und Anzahl der Buttons (1 bis 8) je Alkoholart frei konfigurieren sowie Standard-Alkoholgehalt (`% Vol.`) einstellen.
3. **Erinnerungen:** Optionale tägliche Benachrichtigung zu frei wählbarer Uhrzeit (Standard `20:00 Uhr`), automatische Wiederplanung nach Neustart (`BOOT_COMPLETED`) und Test-Benachrichtigung.
4. **Datensicherung (CSV):** Tagebuch als UTF-8-CSV (mit BOM und `;` für Excel/Calc) exportieren oder eine exportierte CSV-Datei mit automatischem Duplikat-Schutz wieder importieren.
5. **Darstellung & Berechtigungen:** Anzeige der aktuellen Android-System-Schriftgröße mit Direktlink zu den Display-Einstellungen, Telefon-Berechtigung sowie Hinweis & Direktlink zur App-Info für Android-13+-SMS-Einstellungen.

---

## Projektstruktur & Technik

Die App verzichtet bewusst auf externe Drittanbieter-Bibliotheken und nutzt direkt das native **Android SDK 35** (`minSdk 26`, `targetSdk 35`, Java 11 Bytecode, SQLite, native Views, VectorDrawables):

- `AndroidManifest.xml` – Aktivitäten, Berechtigungen (`CALL_PHONE`, `SEND_SMS`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`) und `ReminderReceiver`
- `src/main/java/de/nodrinkbuddy/app/`
  - `MainActivity.java` – Komplette 3-Tab-Oberfläche (`Heute`, `Tagebuch`, `Optionen`), Hybrid-Anruf-Workflow & Android-15-Edge-to-Edge-Insets
  - `ReminderReceiver.java` – BroadcastReceiver für tägliche Erinnerungen & Neustart-Wiederplanung
  - `data/` – `AppDatabaseHelper` (SQLite), `AppPreferences`, `DrinkCategory`, `Models`, `CsvExporter`, `CsvImporter`
  - `domain/` – `DiaryStatsCalculator`, `BuddyOrderHelper`, `QuickAmountHelper`, `ReminderScheduleCalculator`
  - `ui/` – `BuddyTelephonyHelper`, `ReminderScheduler`, `UiKit`
- `src/test/java/de/nodrinkbuddy/app/DomainTests.java` – 10 JVM-Unit-Tests (Reinalkohol, Serien & Meilensteine, Wochenvergleich, Buddy-Reihenfolge, CSV Export/Import Roundtrip, Erinnerungs-Planung, individuelle Mengen-Buttons, Monatskalender)
- `res/` – Hell- & Dunkelmodus-Farbpaletten (Salbeigrün, Tiefblau für Buddy-Elemente, Terrakotta für Alkohol/Löschen), Vektor-Icons, Adaptive App-Logo (zwei umarmende Silhouetten mit Herz-Leerraum)
- `build_apk.sh` – Reproduzierbares Build-, Test-, `zipalign`- und Signier-Skript (`aapt2`, `javac`, `d8`, `zipalign`, `apksigner`)

---

## Selbst neu bauen

Voraussetzungen: JDK 17/21 sowie das Android SDK (`ANDROID_HOME`, Build-Tools `35.0.0`, Platform `android-35`).

Da der private Release-Keystore (`signing/no-drink-buddy-release.jks`) aus Sicherheitsgründen **nicht** im Repository liegt (`.gitignore`), lege vor dem eigenen Build einmalig einen eigenen Keystore an:

```bash
mkdir -p signing
keytool -genkeypair -v \
  -keystore signing/no-drink-buddy-release.jks \
  -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
  -alias nodrinkbuddy
```

Anschließend Tests ausführen und signierte APK bauen:

```bash
NDB_STORE_PASS="<passwort>" NDB_KEY_PASS="<passwort>" ./build_apk.sh
```

---

## Entwicklungsverlauf (Releases)

- **v1.0.0:** Erstversion – Tagebuch (`+10/+50/+200/+500 ml` für Bier, Wein, Spirituosen), CSV-Export, Hybrid-Buddy-Anrufknopf, minimalistische Gamifikation, manuelle Buddy-Reihenfolge.
- **v1.1.0:** Auswählbare 7-Tage-Leiste, CSV-Import mit Duplikat-Schutz, zentrierte Menüleiste, senioren-/brillenfreundliches 2×2-Raster & höhere Kontraste, Android-13+-sicherer SMS-/Messenger-Workflow, umarmende Silhouetten als App-Logo.
- **v1.2.0:** Vereinfachtes App-Logo, optionale Tages-Erinnerung mit Uhrzeit-Auswahl & Neustart-Wiederplanung, optimierte Unterstützung großer Android-System-Schriftgrößen.
- **v1.3.0:** Anpassbare Mengen-Buttons je Alkoholart (Menge & Anzahl), aufgeräumte Optionen in 5 aufklappbaren Kategorien inkl. verschobener CSV-Datensicherung, Monatskalender im Tagebuch mit Klick-Scroll, klarere Versand-Auswahl (*„Text mit anderer App teilen“*), überarbeitetes gefülltes Silhouetten-Logo mit Herz-Leerraum.
- **v1.4.0:** Umfassende Text- & Verständlichkeits-Überarbeitung (eindeutige Meilensteine, entschlackte Startseite mit reinen `ml`-Angaben, Gramm Reinalkohol & ausgeschriebener Vorwochen-Vergleich im Tagebuch, ruhigere Benachrichtigungen & Hilfenachricht).
- **v1.4.1:** Kollisionsfreies Serien-Layout auf `Heute` (ruhiger Kopfbereich + 3-Zeilen-Übersicht für *Längste Serie*, *Letzte 30 Tage* und *Buddy kontaktiert*).
- **v1.4.2:** Tiefblaue Farbpalette (`#1B4978` / `#82B6EE`) gezielt für den Buddy-Anrufknopf und alle direkt verbundenen Buddy-Elemente zur klaren visuellen Trennung von Alkoholfrei (Grün) und Getrunken (Terrakotta).
