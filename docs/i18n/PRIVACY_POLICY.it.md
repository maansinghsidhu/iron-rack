# IronRack — Informativa sulla Privacy

**Ultimo aggiornamento:** 2026-12-03 · **ID Pacchetto:** `io.appfactory.ironrack`

> **Lingue:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | **Italiano** | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Archiviazione Offline-First
Tutti gli allenamenti, le serie, i record personali, gli esercizi personalizzati, le schede personalizzate, i mesocicli e le preferenze vengono archiviati **al 100% localmente sul tuo dispositivo** utilizzando Android Room e DataStore. Le funzionalità principali di allenamento non richiedono alcuna connessione Internet.

## 2. Zero Pubblicità & Zero Tracker
IronRack non contiene **alcun SDK pubblicitario**, **nessuna analisi comportamentale** e **nessuna libreria di tracciamento di terze parti**. I tuoi dati di allenamento non vengono mai venduti né condivisi.

## 3. Modalità Offline Open-Source (Variante `foss`)
La versione open-source `foss` (distribuita su F-Droid, IzzyOnDroid e GitHub Releases) dichiara **zero chiamate di rete** e zero dipendenze da Firebase o Play Services. Tutti i registri di allenamento e i backup restano esclusivamente nella memoria locale del dispositivo.

## 4. Sincronizzazione Cloud Opzionale (Variante `play`)
L'accesso con un account è strettamente opzionale. Se scegli di accedere con Google o Email/Password nella versione Google Play, i tuoi backup degli allenamenti e le preferenze vengono crittografati in transito e salvati in uno spazio Firestore IronRack isolato (`iron-rack`) limitato rigorosamente al tuo ID utente. Puoi disconnetterti con un tocco o eliminare definitivamente il tuo account cloud e i backup sincronizzati in qualsiasi momento dalle **Impostazioni**.

Inoltre, se passi a IronRack Pro su Google Play e tocchi l'analisi del blocco, l'app invia un riepilogo compatto (numero di sessioni, settimana del mesociclo, unità di peso e fatica — mai la tua email) a **Google Gemini (Firebase AI Logic)** per generare suggerimenti di progressione; offline interviene automaticamente il motore euristico locale.

## 5. Controllo Archiviazione Locale & Portabilità dei Dati
Mantieni il pieno controllo sui tuoi dati in ogni momento:
- Esporta l'intero diario in JSON o CSV in qualsiasi momento dalle **Impostazioni** (o come backup crittografato AES-256-GCM in IronRack Pro).
- Svuota i file temporanei della cache di esportazione con un tocco senza influire sugli allenamenti salvati.
- Elimina definitivamente il tuo account cloud e i backup sincronizzati direttamente dall'app o tramite l'[Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Informativa Ufficiale dell'Editore & Link
- Informativa sulla privacy dell'editore: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Eliminazione web dell'account e dei dati: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Avviso su Fitness & Allenamento
IronRack è un diario di allenamento, un calcolatore di dischi per bilanciere e uno strumento per il sovraccarico progressivo — **non** è un dispositivo medico né un servizio di coaching certificato. Le stime dell'1RM e i suggerimenti del coach IA hanno scopo puramente informativo. Allenati sempre entro i tuoi limiti e verifica fisicamente il carico dei dischi sul bilanciere prima di sollevare.
