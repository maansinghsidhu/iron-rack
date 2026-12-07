# IronRack — Datenschutzerklärung

**Stand:** 2026-12-03 · **Paket-ID:** `io.appfactory.ironrack`

> **Sprachen:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | **Deutsch** | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Offline-First-Speicherung
Alle Trainings, Sätze, persönlichen Bestleistungen, eigenen Übungen, eigenen Pläne, Mesozyklen und Einstellungen werden **100 % lokal auf deinem Gerät** mit Android Room und DataStore gespeichert. Die Kerntrainingsfunktionen benötigen keine Internetverbindung.

## 2. Keine Werbung & keine Tracker
IronRack enthält **keine Werbe-SDKs**, **keine Verhaltensanalysen** und **keine Tracking-Bibliotheken von Drittanbietern**. Deine Trainingsdaten werden niemals verkauft oder weitergegeben.

## 3. Open-Source-Offline-Modus (`foss`-Flavor)
Die Open-Source-Version `foss` (veröffentlicht auf F-Droid, IzzyOnDroid und GitHub Releases) deklariert **keinerlei Netzwerkaufrufe** und keine Abhängigkeiten zu Firebase oder Play Services. Alle Trainingsprotokolle und Backups verbleiben ausschließlich im lokalen Gerätespeicher.

## 4. Optionale Cloud-Synchronisierung (`play`-Flavor)
Die Anmeldung mit einem Konto ist strikt optional. Wenn du dich in der Google-Play-Version mit Google oder E-Mail/Passwort anmeldest, werden deine Trainingsbackups und Trainingseinstellungen bei der Übertragung verschlüsselt und in einem isolierten IronRack-Firestore-Bereich (`iron-rack`) gespeichert, der strikt auf deine Benutzer-ID beschränkt ist. Du kannst dich jederzeit mit einem Tippen abmelden oder dein Cloud-Konto samt synchronisierter Backups in den **Einstellungen** dauerhaft löschen.

Wenn du in der Google-Play-Version auf IronRack Pro upgradest und **Trainingsblock analysieren** tippst, werden kompakte Trainingskennzahlen (Einheitenanzahl, Mesozyklus-Woche, Gewichtseinheit, Ermüdungswert — niemals deine E-Mail-Adresse) an **Google Gemini (Firebase AI Logic)** gesendet. Im Offline-Betrieb übernimmt die lokale Heuristik automatisch.

## 5. Lokale Speicherkontrolle & Datenportabilität
Du behältst jederzeit die volle Kontrolle über deine Daten:
- Exportiere dein komplettes Logbuch jederzeit als JSON oder CSV über die **Einstellungen** (oder als AES-256-GCM-verschlüsseltes Backup in IronRack Pro).
- Leere temporäre Export-Cache-Dateien mit einem Tippen, ohne gespeicherte Trainings zu beeinträchtigen.
- Lösche dein Cloud-Konto und synchronisierte Backups dauerhaft direkt in der App oder über das [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Offizielle Herausgeber-Richtlinie & Links
- Datenschutzerklärung des Herausgebers: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Konto- & Datenlöschung im Web: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Fitness- & Trainingshinweis
IronRack ist ein Trainingslogbuch, ein Langhantel-Scheibenrechner und ein Werkzeug für progressive Überlastung — **kein** Medizinprodukt und kein zertifizierter Coaching-Dienst. Geschätzte 1RM-Werte und KI-Coaching-Vorschläge dienen ausschließlich zu Informationszwecken. Trainiere stets im Rahmen deiner Möglichkeiten und überprüfe die physische Scheibenbeladung der Langhantel vor dem Heben.
