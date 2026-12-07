# IronRack 🏋️‍♂️⚙️

> **Sprachen:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | **Deutsch** | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack** ist ein kompromissloses Offline-First-Trainingslogbuch für das Fitnessstudio, ein Tracker für progressive Überlastung und ein interaktiver visueller Langhantel-Scheibenrechner für Kraftsportler, die Wert auf absoluten Datenschutz und null Abo-Paywalls legen. Als kompromisslos datenschutzorientiertes Kraftlogbuch entwickelt, benötigt IronRack kein Konto, funktioniert 100 % offline und überzeugt mit einer rauen industriellen Ästhetik.

---

## 🎨 Design-Identität: Schmiedeeisen & Kreidetafel
IronRack setzt sich mit einer maßgeschneiderten Gestaltung bewusst von generischen Fitness-SaaS-Apps ab:
- **Oberflächen**: Rohes Gusseisen-Graphit (`#131518`) kombiniert mit Kreide-Leinen-Typografie (`#F5F3EE`).
- **Akzente**: Internationale Wettkampfscheiben-Farbcodierung (25 kg Karmesinrot `#DC2626`, 20 kg Kobaltblau `#2563EB`, 15 kg Gold `#EAB308`, 10 kg Smaragdgrün `#16A34A`).
- **Typografie**: Verdichtete industrielle **Barlow Condensed**-Überschriften kombiniert mit tabellarischen **JetBrains Mono**-Gewichtsanzeigen.
- **Superkraft**: Interaktiver Canvas-Langhantel-Scheiben-Visualizer.

---

## ✨ Funktionen

### Kostenlose Basis (100 % Offline, Keine Werbung, Keine Abos)
- **Unbegrenztes Trainingslogging**: Erfasse Sätze, Wiederholungen, Gewicht, RPE (Rate of Perceived Exertion) und RIR inklusive Supersatz-Unterstützung.
- **Visueller Langhantel-Scheibenrechner**: Interaktiver Canvas-Hülsen-Visualizer für kg- und lb-Scheiben, eigene Stangengewichte und Verschlüsse.
- **Offline-Übungsbibliothek**: Über 120 vorinstallierte Übungen nach Muskelgruppen sowie Starterpläne (PPL, Ober-/Unterkörper, 5×5).
- **Automatische PRs & 1RM**: Erkennung persönlicher Rekorde in Echtzeit und geschätztes 1-Rep-Max (Epley, Brzycki, Lombardi).
- **Pausentimer-Suite**: Integrierter Pausentimer mit Schnelleinstellungen-Kachel und Live-Benachrichtigungscountdown (`+30s` / `Überspringen`).
- **Datenfreiheit**: Vollständiger Offline-Export und -Import als JSON und CSV.

### Pro-Stufe (IronRack Pro)
- **Mesozyklus- & Periodisierungsplaner**: Mehrwöchige Trainingsblöcke mit automatisch berechneten Progressionszielen und Deload-Wochen.
- **Volumen-Heatmap & Analysen**: Detaillierte wöchentliche Muskelgruppen-Volumenbalance und Ermüdungstracking.
- **Eigener Scheibenbestand & Aufwärm-Generator**: Hinterlege deinen genauen Scheibenbestand und generiere Aufwärmsätze mit exakter Beladung.
- **KI-Mesozyklus-Coach**: Analysiert Volumen, RPE-Trends und PR-Plateaus für intelligente Gewichts- und Wiederholungsempfehlungen.
- **Verschlüsselte Backups & PDF-Trainingsberichte**.

---

## 🛠️ Dual-Flavors (`foss` vs. `play`)
- **`foss`**: 100 % Open Source, keine Analysen/Tracker, keine Firebase-/Play-Services-Abhängigkeiten, reproduzierbares APK für F-Droid & GitHub Releases.
- **`play`**: Google-Play-AAB-Release mit optionalem Google OAuth (Credential Manager), Firebase Cloud Sync und KI-Coaching über Firebase AI Logic.

---

## 🚀 Bauen & Testen

### Voraussetzungen
- JDK 17
- Android SDK (compileSdk 36, targetSdk 36, minSdk 26)

### Build-Befehle
```bash
# FOSS Debug-APK bauen
./gradlew assembleFossDebug

# FOSS Release-APK bauen (reproduzierbar)
./gradlew assembleFossRelease

# JVM-Unit- & Robolectric-Tests ausführen
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Datenschutzgarantie
IronRack hat **keine Cloud-Pflicht**, **keine Telemetrie** und **keine Werbe-SDKs von Drittanbietern**. Deine Trainingsdaten gehören ausschließlich dir.

---

## 📄 Lizenz
Lizenziert unter der MIT-Lizenz – Details siehe [LICENSE](../../LICENSE).
