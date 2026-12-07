# IronRack — Politique de confidentialité

**Dernière mise à jour :** 2026-12-03 · **ID du paquet :** `io.appfactory.ironrack`

> **Langues :** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | **Français** | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Stockage hors ligne prioritaire
Tous les entraînements, séries, records personnels, exercices personnalisés, programmes personnalisés, mésocycles et préférences sont stockés **100% localement sur votre appareil** via Android Room et DataStore. Les fonctionnalités principales d'entraînement ne nécessitent aucune connexion internet.

## 2. Zéro publicité et zéro traceur
IronRack ne contient **aucun SDK publicitaire**, **aucune analyse comportementale** et **aucune bibliothèque de suivi tierce**. Vos données d'entraînement ne sont jamais vendues ni partagées.

## 3. Mode hors ligne open source (Édition `foss`)
La version open source `foss` (distribuée sur F-Droid, IzzyOnDroid et GitHub Releases) ne déclare **aucun appel réseau** et aucune dépendance Firebase ou Play Services. Tous les journaux et sauvegardes restent exclusivement dans le stockage local de l'appareil.

## 4. Synchronisation cloud optionnelle (Édition `play`)
La connexion à un compte est strictement optionnelle. Si vous choisissez de vous connecter avec Google ou par e-mail/mot de passe dans la version Google Play, vos sauvegardes d'entraînement et préférences sont chiffrées en transit et stockées dans un espace Firestore isolé d'IronRack (`iron-rack`) strictement lié à votre identifiant utilisateur. Vous pouvez vous déconnecter en un geste ou supprimer définitivement votre compte cloud et vos sauvegardes synchronisées à tout moment depuis **Réglages**.

De plus, si vous passez à IronRack Pro sur Google Play et appuyez sur **Analyser le bloc d'entraînement**, l'application envoie un résumé synthétique (nombre de séances, semaine de mésocycle, unité, score de fatigue — jamais votre e-mail) à **Google Gemini (Firebase AI Logic)** ; hors ligne, le moteur heuristique local prend le relais automatiquement.

## 5. Contrôle local et portabilité des données
Vous gardez un contrôle total sur vos données à tout moment :
- Exportez votre carnet complet au format JSON ou CSV à tout moment depuis **Réglages** (ou en sauvegarde chiffrée AES-256-GCM dans IronRack Pro).
- Videz les fichiers temporaires du cache d'export en un geste sans affecter les séances enregistrées.
- Supprimez définitivement votre compte cloud et vos sauvegardes synchronisées directement depuis l'application ou via le [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Politique officielle de l'éditeur et liens
- Politique de confidentialité de l'éditeur : [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Suppression de compte et de données en ligne : [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Avertissement fitness et entraînement
IronRack est un carnet d'entraînement, un calculateur de disques et un outil de surcharge progressive — **pas** un dispositif médical ni un service de coaching certifié. Les estimations de 1RM et suggestions du Coach IA sont fournies à titre informatif uniquement. Entraînez-vous toujours dans la limite de vos capacités et vérifiez physiquement la charge sur la barre avant de soulever.
