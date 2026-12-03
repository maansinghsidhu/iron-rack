# IronRack 🏋️‍♂️⚙️

> **Langues :** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | **Français** | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack** est un carnet d'entraînement hors ligne prioritaire, un outil de suivi de surcharge progressive et un calculateur visuel interactif de disques olympiques conçu pour les athlètes de force attachés à la confidentialité absolue et sans abonnement imposé. Pensé comme l'alternative open source ultime à Strong et Hevy, IronRack ne nécessite aucun compte, fonctionne 100% hors ligne et adopte une esthétique industrielle brute.

---

## 🎨 Identité visuelle : Acier Forgé & Tableau Noir
IronRack se démarque des applications fitness SaaS génériques avec une identité propre :
- **Surfaces** : Graphite fonte brute (`#131518`) associé à une typographie craie-lin (`#F5F3EE`).
- **Accents** : Code couleur international des disques de compétition (25kg cramoisi `#DC2626`, 20kg cobalt `#2563EB`, 15kg or `#EAB308`, 10kg émeraude `#16A34A`).
- **Typographie** : Titres industriels condensés **Barlow Condensed** associés aux chiffres tabulaires **JetBrains Mono**.
- **Superpouvoir** : Visualiseur interactif sur Canvas de chargement des disques sur le manchon.

---

## ✨ Fonctionnalités

### Offre Gratuite (100% Hors ligne, Zéro Pub, Zéro Abonnement)
- **Journalisation illimitée** : Suivez séries, répétitions, poids, RPE et RIR avec gestion des supersets.
- **Calculateur visuel de disques** : Visualiseur interactif sur Canvas pour disques en kg et lb, barres personnalisées et colliers fractionnés.
- **Bibliothèque d'exercices hors ligne** : Plus de 120 exercices préchargés par groupe musculaire et programmes de départ (PPL, Haut/Bas, 5x5).
- **PR automatiques et 1RM** : Détection en temps réel des records personnels et calcul du 1RM estimé (Epley, Brzycki, Lombardi).
- **Minuteur de repos complet** : Minuteur intégré avec tuile Paramètres Rapides et compte à rebours en direct dans la notification (`+30s` / `Passer`).
- **Liberté des données** : Export et import complets hors ligne aux formats JSON et CSV.

### Offre Pro (IronRack Pro)
- **Planificateur de Mésocycles et Périodisation** : Blocs multi-semaines avec objectifs automatiques de surcharge progressive et semaines de décharge.
- **Carte de volume et analyses** : Bilan hebdomadaire détaillé du volume par groupe musculaire et suivi de la fatigue.
- **Stock personnalisé et gammes d'échauffement** : Configurez les disques exacts de votre salle et générez des séries d'échauffement avec chargement précis.
- **Coach IA Mésocycles** : Analyse volume, tendances RPE et plateaux de PR pour recommander des progressions intelligentes de charge et répétitions.
- **Sauvegardes chiffrées et rapports d'entraînement PDF**.

---

## 🛠️ Doubles éditions (`foss` vs `play`)
- **`foss`** : 100% open source, zéro analyse/traceur, zéro dépendance Firebase ou Play Services, APK reproductible pour F-Droid et GitHub Releases.
- **`play`** : Version AAB Google Play prenant en charge Google OAuth optionnel (Credential Manager), synchronisation cloud Firebase et coaching IA via Firebase AI Logic.

---

## 🚀 Compilation et tests

### Prérequis
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### Commandes de compilation
```bash
# Compiler l'APK Debug FOSS
./gradlew assembleFossDebug

# Compiler l'APK Release FOSS (Reproductible)
./gradlew assembleFossRelease

# Exécuter les tests unitaires JVM et Robolectric
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Garantie de confidentialité
IronRack n'a **aucune exigence cloud**, **aucune télémétrie** et **aucun SDK publicitaire tiers**. Vos entraînements vous appartiennent exclusivement.

---

## 📄 Licence
Distribué sous licence MIT — voir le fichier [LICENSE](../../LICENSE) pour plus de détails.
