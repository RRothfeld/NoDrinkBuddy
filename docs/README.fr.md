<div align="center">

<img src="logo.png" alt="Logo No-Drink Buddy" width="112" />

# No-Drink Buddy

[English](../README.md) · [Deutsch](README.de.md) · **Français**

**Suivez vos jours sans alcool en toute sérénité — et appelez une personne de confiance en un geste en cas d'envie.**

Une application Android légère, contrastée et lisible (adaptée aux grandes polices et aux lunettes) pour suivre et réduire sa consommation d'alcool — **gratuite, sans publicité, 100 % hors ligne, multilingue (FR / EN / DE) et Open Source (FOSS)**.

[![Licence : MIT](https://img.shields.io/badge/Licence-MIT_(FOSS)-175C45?style=for-the-badge)](../LICENSE)
[![Pub & Suivi : Aucun](https://img.shields.io/badge/Pub_%26_Suivi-Aucun_(100%25_Hors_ligne)-1B4978?style=for-the-badge)](#vie-privée--open-source)
[![Langues : FR | EN | DE](https://img.shields.io/badge/Langues-FR_%7C_EN_%7C_DE-175C45?style=for-the-badge)](#fonctionnalités)
[![Android : 8.0+](https://img.shields.io/badge/Android-8.0%2B_(API_26%E2%80%9335)-36433C?style=for-the-badge)](#installation-en-3-étapes)
[![Dernière version](https://img.shields.io/badge/Version-v1.5.0-1B4978?style=for-the-badge)](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest)

---

### ⬇️ Télécharger la dernière APK Android

<h2><a href="https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk">📥 Télécharger No-Drink-Buddy-v1.5.0.apk</a></h2>

<sub>
  <strong>Version 1.5.0</strong> &nbsp;·&nbsp; Android 8.0 – 15+ &nbsp;·&nbsp; ~110 Ko &nbsp;·&nbsp; APK signée (v2/v3) &nbsp;·&nbsp; <a href="https://github.com/RRothfeld/NoDrinkBuddy/releases/latest">GitHub Releases</a> &nbsp;·&nbsp; Fichier direct : <a href="../dist/No-Drink-Buddy-v1.5.0.apk?raw=true"><code>dist/No-Drink-Buddy-v1.5.0.apk</code></a>
</sub>

</div>

---

## Vie privée & Open Source

No-Drink Buddy est conçu pour que vos données personnelles et votre journal restent **strictement sur votre smartphone** :

- **100 % gratuit & Open Source ([Licence MIT](../LICENSE)) :** Code source intégralement auditable — aucun abonnement, aucun achat intégré.
- **Aucune publicité, aucun suivi, aucun compte :** Aucun SDK publicitaire, aucune télémétrie, aucun cloud, aucune inscription.
- **100 % hors ligne garanti techniquement :** L'application ne demande même **pas la permission `INTERNET`** dans [`AndroidManifest.xml`](../AndroidManifest.xml). Android bloque toute connexion réseau au niveau du système.
- **Zéro dépendance tierce :** Développée purement avec le SDK Android natif (`~110 Ko`) — simple à inspecter et à compiler soi-même.

---

## Captures d'écran

<table>
  <tr>
    <td align="center" width="25%">
      <img src="screenshots/fr/01_aujourdhui_buddy.png" alt="Aujourd'hui – Bouton Buddy et série" width="210" /><br/>
      <strong>1. Aide Buddy &amp; Série</strong><br/>
      <sub>Appel direct, 7 derniers jours &amp; objectifs</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/fr/02_aujourdhui_saisie.png" alt="Aujourd'hui – Saisie rapide" width="210" /><br/>
      <strong>2. Saisie rapide</strong><br/>
      <sub>Grands boutons 2×2 personnalisables</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/fr/03_journal_calendrier.png" alt="Journal – Calendrier mensuel et bilan" width="210" /><br/>
      <strong>3. Journal &amp; Calendrier</strong><br/>
      <sub>Vue mensuelle, alcool pur &amp; liste quotidienne</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/fr/04_parametres.png" alt="Options – 5 catégories repliables" width="210" /><br/>
      <strong>4. Options &amp; Langues</strong><br/>
      <sub>5 catégories, ordre des buddies, FR/EN/DE &amp; CSV</sub>
    </td>
  </tr>
</table>

<sub>*Note : Les captures d'écran présentent des données fictives d'exemple (noms, numéros et entrées).*</sub>

---

## Installation en 3 étapes

Nécessite **Android 8.0 (API 26)** ou supérieur.

1. **Télécharger l'APK :** Téléchargez [**`No-Drink-Buddy-v1.5.0.apk`**](https://github.com/RRothfeld/NoDrinkBuddy/releases/latest/download/No-Drink-Buddy-v1.5.0.apk) directement sur votre smartphone Android.
2. **Installer :** Ouvrez le fichier téléchargé et autorisez une seule fois **« Installer des applications inconnues »** pour votre navigateur ou gestionnaire de fichiers.
3. **Configurer :** Ouvrez l'application, allez dans **Options → 1. No-Drink Buddies & Aide**, ajoutez une ou plusieurs personnes de confiance (manuellement ou depuis vos contacts) et autorisez si souhaité les appels directs.

> **Mises à jour sans perte de données :** Toutes les versions officielles sont signées avec la même clé. Il suffit d'installer une nouvelle APK par-dessus l'ancienne pour conserver votre journal et vos buddies.
>
> **Note SMS (Android 13+) :** Android bloque par défaut l'envoi silencieux de SMS pour les applications installées hors Play Store. No-Drink Buddy ouvre donc simplement votre application SMS habituelle avec tous les destinataires et le texte préremplis — ou partage le message vers l'application de votre choix (Signal, WhatsApp, etc.). L'envoi direct peut être activé en option dans les infos de l'application Android (*« Autoriser les paramètres restreints »*).

---

## Fonctionnalités

### Accueil (`Aujourd'hui`)
- **Grand bouton bleu profond « Appeler un No-Drink Buddy » :** Appelle immédiatement votre `#1 Buddy principal` dès que l'envie de boire apparaît.
- **Relais simple avec plusieurs buddies :** Si le buddy `#1` ne répond pas et que vous revenez dans l'app, une carte propose aussitôt d'appeler le buddy `#2` ou d'envoyer un message à tous.
- **Message à tous les buddies :** Ouvre l'application SMS préremplie ou partage le texte vers n'importe quelle messagerie.
- **Gamification calme et motivante :** Série en cours de jours sans alcool, objectifs atteints (*« Objectif atteint : 2 semaines sans alcool »*), barre de progression vers le prochain palier, **Plus longue série**, **30 derniers jours** et compteur **Buddy contacté**.
- **Barre interactive sur 7 jours & saisie rapide :** Appuyez sur l'un des 7 derniers jours pour y enregistrer une boisson. Grands boutons en grille 2 colonnes pour **Bière**, **Vin** et **Spiritueux** (par défaut : `+10`, `+50`, `+200`, `+500 ml`), sélecteur de date et bouton **Annuler**.

### Journal (`Journal`)
- **Calendrier mensuel :** Jours colorés (**Vert** = *Sans alcool*, **Terre cuite** = *Consommé*). Appuyez sur un jour pour défiler directement vers sa fiche dans la liste ci-dessous.
- **Bilan 30 jours & 7 jours :** Jours sans alcool sur les 30 derniers jours ainsi que l'estimation d'**alcool pur en grammes** sur les 7 derniers jours avec comparaison explicite par rapport à la semaine précédente.
- **Liste quotidienne chronologique :** Jours sans alcool mis en valeur ; jours consommés dépliables avec heures, quantités et suppression sécurisée.

### Options (`Options` – 5 catégories repliables)
1. **No-Drink Buddies & Aide :** Ajout manuel ou depuis les contacts, réorganisation simple avec `↑` / `↓`, personnalisation du modèle de message d'aide.
2. **Boissons & Boutons de volume :** Personnalisation du nombre (1 à 8) et des volumes en ml par catégorie, ainsi que du degré d'alcool par défaut (`% vol.`).
3. **Rappels :** Notification quotidienne facultative à l'heure choisie (par défaut `20:00`), replanifiée automatiquement après redémarrage du téléphone.
4. **Sauvegarde (CSV) :** Export complet du journal en CSV UTF-8 (compatible Excel/LibreOffice) et import CSV (FR/EN/DE) avec protection automatique contre les doublons.
5. **Affichage, langue & autorisations :** Sélecteur de langue intégré (**Système**, **English**, **Deutsch**, **Français**), adaptation automatique à la **taille de police système Android**, mode clair & sombre et raccourcis vers les réglages.

---

## Autorisations expliquées

| Autorisation | Utilité | Obligatoire ? |
| :--- | :--- | :---: |
| **`INTERNET`** | **Absente** — l'application ne peut techniquement pas accéder à Internet. | ❌ Jamais |
| `CALL_PHONE` | Lance l'appel directement via *« Appeler un No-Drink Buddy »* (sinon le clavier téléphonique s'ouvre prérempli). | Optionnel |
| `SEND_SMS` | Uniquement si vous activez en option l'envoi direct de SMS (par défaut, l'app SMS ou le menu de partage est utilisé sans cette permission). | Optionnel |
| `POST_NOTIFICATIONS` | Affiche le rappel quotidien optionnel (Android 13+). | Optionnel |
| `RECEIVE_BOOT_COMPLETED` | Replanifie votre rappel quotidien après un redémarrage du téléphone. | Automatique |

---

## Compiler depuis les sources

No-Drink Buddy se compile directement avec le **SDK Android 35** natif (`minSdk 26`, `targetSdk 35`, bytecode Java 11, zéro bibliothèque tierce).

Prérequis : **JDK 17/21** et **Android SDK** (`ANDROID_HOME`, Build-Tools `35.0.0`, Platform `android-35`).

```bash
mkdir -p signing
keytool -genkeypair -v \
  -keystore signing/no-drink-buddy-release.jks \
  -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 \
  -alias nodrinkbuddy

NDB_STORE_PASS="<mot-de-passe>" ./build_apk.sh
```

Les versions officielles sont testées, signées et publiées automatiquement via [`.github/workflows/build-apk.yml`](../.github/workflows/build-apk.yml).

---

## Avertissement & Licence

> **Avertissement médical :** No-Drink Buddy est un outil personnel d'auto-suivi et ne remplace pas un avis ou un suivi médical, psychologique ou thérapeutique. En cas de besoin d'aide en France, vous pouvez contacter **Alcool Info Service** au **0 980 980 930** (appel anonyme et non surtaxé).

Publié sous **[Licence MIT](../LICENSE)**.

---

## Note sur l'utilisation de l'IA

Cette application a été développée avec l'aide de Google Antigravity (Gemini).
