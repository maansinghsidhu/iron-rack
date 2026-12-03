# IronRack 🏋️‍♂️⚙️

> **Lingue:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Italiano** | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack** è un diario di allenamento in palestra offline-first d'élite, tracker per il sovraccarico progressivo e calcolatore visivo interattivo dei dischi per bilanciere, progettato per atleti di forza che esigono privacy assoluta e zero abbonamenti obbligatori. Creato come alternativa open-source definitiva a Strong e Hevy, IronRack non richiede alcun account, funziona al 100% offline e presenta un'estetica industriale grezza.

---

## 🎨 Identità di Design: Ferro Forgiato & Lavagna da Palestra
IronRack si distingue dai soliti SaaS generici per il fitness con un'estetica su misura:
- **Superfici**: Grafite ghisa grezza (`#131518`) abbinata a tipografia lino-gesso (`#F5F3EE`).
- **Accenti**: Codifica colori internazionale dei dischi da gara (25kg cremisi `#DC2626`, 20kg cobalto `#2563EB`, 15kg oro `#EAB308`, 10kg smeraldo `#16A34A`).
- **Tipografia**: Titoli industriali condensati **Barlow Condensed** abbinati a letture tabellari dei carichi in **JetBrains Mono**.
- **Superpotere**: Visualizzatore Canvas Interattivo del Caricamento Dischi sul Bilanciere.

---

## ✨ Funzionalità

### Piano Gratuito (100% Offline, Zero Pubblicità, Zero Abbonamenti)
- **Registrazione Illimitata**: Traccia serie, ripetizioni, carico, RPE (Rate of Perceived Exertion) e RIR con supporto alle superserie.
- **Calcolatore Visivo Dischi Bilanciere**: Visualizzatore canvas interattivo per dischi in kg e lb, bilancieri personalizzati e fermadischi frazionari.
- **Libreria Esercizi Offline**: Oltre 120 esercizi precaricati organizzati per gruppo muscolare, più schede iniziali (PPL, Parte Superiore/Inferiore, 5x5).
- **PR Automatici & 1RM**: Rilevamento in tempo reale dei record personali e stime 1-Rep Max (Epley, Brzycki, Lombardi).
- **Suite Timer di Recupero**: Timer integrato con riquadro Impostazioni Rapide e conto alla rovescia in notifica (`+30s` / `Salta`).
- **Libertà sui Dati**: Esportazione e importazione completa offline in JSON e CSV.

### Livello Pro (IronRack Pro)
- **Pianificatore Mesociclo & Periodizzazione**: Blocchi multi-settimana con obiettivi di sovraccarico calcolati automaticamente e settimane di scarico.
- **Mappa Volume & Analisi**: Analisi approfondita dell'equilibrio muscolare settimanale e monitoraggio della fatica.
- **Inventario Dischi & Generatore Riscaldamento**: Configura i dischi esatti della tua palestra e genera serie di riscaldamento con il carico preciso.
- **Coach IA Mesociclo**: Analizza volume, trend RPE e stalli dei PR per suggerire progressioni intelligenti di carico e ripetizioni.
- **Backup Crittografati & Report PDF di Allenamento**.

---

## 🛠️ Doppia Versione (`foss` vs `play`)
- **`foss`**: 100% open-source, zero analisi/tracker, nessuna dipendenza Firebase/Play Services, APK riproducibile per F-Droid & GitHub Releases.
- **`play`**: Release AAB Google Play con supporto opzionale a Google OAuth (Credential Manager), Firebase Cloud Sync e Coaching IA tramite Firebase AI Logic.

---

## 🚀 Compilazione e Test

### Prerequisiti
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### Comandi di Build
```bash
# Compila APK Debug FOSS
./gradlew assembleFossDebug

# Compila APK Release FOSS (Riproducibile)
./gradlew assembleFossRelease

# Esegui Test Unitari JVM & Robolectric
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Garanzia di Privacy
IronRack non ha **alcun obbligo cloud**, **nessuna telemetria** e **nessun SDK pubblicitario di terze parti**. I tuoi allenamenti appartengono esclusivamente a te.

---

## 📄 Licenza
Rilasciato sotto Licenza MIT — vedi il file [LICENSE](../../LICENSE) per i dettagli.
