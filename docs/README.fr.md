# No-Drink Buddy

[English](../README.md) · [Deutsch](README.de.md) · **Français**

**Une application Android légère et contrastée pour suivre sa consommation d'alcool et appeler un proche en un geste — gratuite, sans publicité, 100 % hors ligne et Open Source (FOSS).**

[![Licence : MIT](https://img.shields.io/badge/Licence-MIT%20(FOSS)-175C45.svg)](../LICENSE)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84.svg)](#installation)
[![Sans pub ni suivi](https://img.shields.io/badge/Pub%20%26%20Tracking-Aucun-2E7D32.svg)](#vie-priv%C3%A9e--foss)
[![Langues](https://img.shields.io/badge/Langues-EN%20%7C%20DE%20%7C%20FR-1B4978.svg)](#fonctionnalit%C3%A9s)
[![Dernière version](https://img.shields.io/badge/Version-v1.5.0-B84B24.svg)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)

---

> ### Télécharger la dernière APK Android
>
> **[Télécharger No-Drink-Buddy-v1.5.0.apk (GitHub Release)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk)**
>
> Toutes les versions : **[GitHub Releases](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)** · Fichier direct dans le dépôt : [`dist/No-Drink-Buddy-v1.5.0.apk`](../dist/No-Drink-Buddy-v1.5.0.apk)

---

## Vie privée & FOSS

- **100 % gratuit & Open Source :** Publié sous [licence MIT](../LICENSE) — tout le code source est ouvert et vérifiable.
- **Aucune publicité, aucun abonnement, aucun achat intégré.**
- **Aucun tracking & aucun compte :** Pas de SDK d'analyse, pas de cloud obligatoire, pas d'inscription.
- **100 % hors ligne :** No-Drink Buddy ne demande même pas l'autorisation `INTERNET` dans [`AndroidManifest.xml`](../AndroidManifest.xml). Toutes les données restent uniquement sur votre appareil et peuvent être sauvegardées à tout moment au format CSV.

## Captures d'écran

| Aide Buddy & Série | Saisie rapide | Journal & Calendrier | Options & Langue |
| :---: | :---: | :---: | :---: |
| ![Écran Aujourd'hui – Aide Buddy et série](screenshots/fr/01_aujourdhui_buddy.png) | ![Écran Aujourd'hui – Saisie rapide](screenshots/fr/02_aujourdhui_saisie.png) | ![Journal – Calendrier mensuel](screenshots/fr/03_journal_calendrier.png) | ![Options et langue](screenshots/fr/04_parametres.png) |

## Fonctionnalités

- **Appel d'un buddy en un geste :** Grand bouton bleu profond *« Appeler un No-Drink Buddy »* qui appelle immédiatement votre `#1 Buddy principal` dès que l'envie de boire apparaît.
- **Relais simple avec plusieurs buddies :** Si le buddy `#1` ne répond pas et que vous revenez dans l'application, une carte propose aussitôt d'appeler le buddy `#2` ou d'envoyer un message à tous. Réorganisez l'ordre à tout moment avec `↑` / `↓`.
- **Message à tous les buddies :** Ouvre votre application SMS préremplie avec tous les buddies et un texte personnalisable, ou partage le message vers n'importe quelle messagerie (Signal, WhatsApp, Threema, etc.).
- **Gamification calme :** Affichage clair de votre série de jours sans alcool, objectifs atteints (*« Objectif atteint : 2 semaines sans alcool »*), barre de progression, **Plus longue série**, **30 derniers jours** et compteur **Buddy contacté**.
- **Barre interactive sur 7 jours & saisie rapide :** Appuyez sur l'un des 7 derniers jours pour y enregistrer une boisson. Grands boutons 2×2 pour **Bière**, **Vin** et **Spiritueux** (par défaut `+10`, `+50`, `+200`, `+500 ml`), personnalisables en nombre (1 à 8) et en volume, plus **Annuler**.
- **Calendrier mensuel & journal :** Calendrier coloré (**Vert** = *Sans alcool*, **Terre cuite** = *Consommé*) qui défile vers la fiche du jour au clic, bilan sur 30 jours et estimation d'alcool pur (`g`) sur 7 jours avec comparaison par rapport à la semaine précédente.
- **Rappel quotidien :** Notification bienveillante facultative à l'heure choisie (par défaut `20:00`), replanifiée automatiquement après redémarrage.
- **Export & Import CSV :** Export complet du journal en CSV UTF-8 et import de sauvegardes (FR / EN / DE) avec protection contre les doublons.
- **Lisible, multilingue & mode sombre :** Disponible en **Français**, **English** et **Deutsch** (langue système automatique ou sélection directe dans les options), s'adapte automatiquement à la **taille de police système Android** et prend en charge les thèmes clair & sombre.

## Installation

Prérequis : **Android 8.0 (API 26)** ou plus récent.

1. Téléchargez la dernière APK via le lien ci-dessus ([`No-Drink-Buddy-v1.5.0.apk`](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk)).
2. Ouvrez le fichier téléchargé sur votre smartphone Android (depuis les notifications ou l'application *Téléchargements*).
3. Lors de la première installation, autorisez ponctuellement **« Installer des applis inconnues »** pour votre navigateur ou gestionnaire de fichiers.
4. Appuyez sur **Installer**, puis ajoutez au moins un buddy dans **Options → 1. No-Drink Buddies & Aide**.

> **Mises à jour :** Toutes les APK officielles sont signées avec la même clé de release. Les nouvelles versions s'installent directement par-dessus l'ancienne sans perdre vos données.
>
> **Note SMS (Android 13+) :** Android bloque par défaut l'envoi silencieux de SMS pour les apps installées hors Play Store. No-Drink Buddy ouvre donc votre app SMS préremplie avec tous les destinataires et le texte, ou partage le message via une autre application. L'envoi direct peut être activé en option dans les infos de l'application Android (*« Autoriser les paramètres restreints »*).

## Autorisations

| Autorisation | Utilité | Obligatoire ? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Absente** — l'application ne peut techniquement pas accéder à Internet. | Jamais |
| `CALL_PHONE` | Lance l'appel directement via *« Appeler un No-Drink Buddy »* (sinon ouvre le clavier prérempli). | Optionnel |
| `SEND_SMS` | Uniquement si l'envoi direct de SMS est activé en option (par défaut : app SMS ou menu de partage). | Optionnel |
| `POST_NOTIFICATIONS` | Affiche le rappel quotidien optionnel (Android 13+). | Optionnel |
| `RECEIVE_BOOT_COMPLETED` | Replanifie le rappel quotidien après un redémarrage du téléphone. | Automatique |

## Compiler depuis les sources

Prérequis : JDK 17+ (JDK 21 recommandé) et Android SDK (API 35, Build-Tools `35.0.0`). Zéro dépendance tierce.

```bash
mkdir -p signing
keytool -genkeypair -v \
  -keystore signing/no-drink-buddy-release.jks \
  -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
  -alias nodrinkbuddy

NDB_STORE_PASS="<mot-de-passe>" ./build_apk.sh
```

## Licence

Ce projet est distribué sous [licence MIT](../LICENSE).

> **Avertissement médical :** No-Drink Buddy est un outil personnel d'auto-suivi et ne remplace pas un avis ou un suivi médical, psychologique ou thérapeutique. En France : **Alcool Info Service** au **0 980 980 930**.

## Note sur l'utilisation de l'IA

Cette application a été développée avec l'aide de **Google Antigravity (Gemini)**.
