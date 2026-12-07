# IronRack 🏋️‍♂️⚙️

> **Bahasa:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | **Bahasa Indonesia** | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack** adalah catatan latihan gym offline-first unggulan, pelacak beban progresif, dan kalkulator pelat barbel visual interaktif yang dibangun untuk atlet kekuatan yang menghargai privasi mutlak tanpa biaya langganan wajib. Dirancang sebagai catatan kekuatan open-source yang mengutamakan privasi, IronRack tidak memerlukan akun, beroperasi 100% offline, dan hadir dengan estetika industrial yang tangguh.

---

## 🎨 Identitas Desain: Besi Tempa & Papan Kapur Gym
IronRack menjauh dari desain SaaS kebugaran yang seragam dengan estetika khusus:
- **Permukaan**: Grafit besi cor mentah (`#131518`) dipadukan dengan tipografi putih kapur (`#F5F3EE`).
- **Aksen**: Pengkodean warna pelat kompetisi internasional (25kg merah tua `#DC2626`, 20kg kobalt `#2563EB`, 15kg emas `#EAB308`, 10kg zamrud `#16A34A`).
- **Tipografi**: Tajuk display industrial **Barlow Condensed** dipadukan dengan angka beban tabular **JetBrains Mono**.
- **Kekuatan Super**: Visualisator Lengan Barbel Kanvas Interaktif untuk Pengisian Pelat.

---

## ✨ Fitur

### Paket Gratis (100% Offline, Tanpa Iklan, Tanpa Langganan)
- **Pencatatan Latihan Tanpa Batas**: Catat set, repetisi, beban, RPE (Rate of Perceived Exertion), dan RIR dengan dukungan superset.
- **Kalkulator Pelat Barbel Visual**: Visualisator kanvas lengan barbel interaktif untuk pelat kg dan lb, berat bar kustom, serta penjepit fraksional.
- **Pustaka Gerakan Offline**: 120+ gerakan bawaan berdasarkan kelompok otot, plus rutinitas pemula (PPL, Atas/Bawah, 5x5).
- **PR & 1RM Otomatis**: Deteksi rekor pribadi secara real-time dan estimasi 1-Rep Max (Epley, Brzycki, Lombardi).
- **Suite Timer Istirahat**: Timer istirahat bawaan dengan pintasan ubin Setelan Cepat dan hitung mundur notifikasi langsung (`+30s` / `Lewati`).
- **Kebebasan Data**: Ekspor/impor cadangan offline JSON dan CSV penuh.

### Paket Pro (IronRack Pro)
- **Perencana Mesosiklus & Periodisasi**: Blok latihan multi-minggu dengan target beban progresif otomatis dan minggu deload.
- **Peta Panas Volume & Analitik**: Analisis mendalam keseimbangan volume kelompok otot mingguan dan pelacakan kelelahan.
- **Inventaris Pelat Kustom & Generator Pemanasan**: Atur stok pelat gym Anda secara tepat dan buat set pemanasan otomatis beserta susunan pelatnya.
- **Pelatih Mesosiklus AI**: Menganalisis volume, tren RPE, dan stagnasi PR untuk merekomendasikan progres beban dan repetisi yang cerdas.
- **Cadangan Terenkripsi & Laporan Latihan PDF**.

---

## 🛠️ Dua Varian (`foss` vs `play`)
- **`foss`**: 100% sumber terbuka, tanpa analitik/pelacak, tanpa dependensi Firebase/Play Services, APK yang dapat direproduksi untuk F-Droid & GitHub Releases.
- **`play`**: Rilis AAB Google Play yang mendukung Google OAuth opsional (Credential Manager), Sinkronisasi Cloud Firebase, dan Pelatih AI melalui Firebase AI Logic.

---

## 🚀 Membangun & Menguji

### Prasyarat
- JDK 17
- Android SDK (compileSdk 36, targetSdk 36, minSdk 26)

### Perintah Build
```bash
# Bangun APK Debug FOSS
./gradlew assembleFossDebug

# Bangun APK Rilis FOSS (Reproducible)
./gradlew assembleFossRelease

# Jalankan Unit Test JVM & Robolectric
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Jaminan Privasi
IronRack **tidak mewajibkan cloud**, **tanpa telemetri**, dan **tanpa SDK iklan pihak ketiga**. Data latihan Anda sepenuhnya milik Anda.

---

## 📄 Lisensi
Dilisensikan di bawah Lisensi MIT — lihat file [LICENSE](../../LICENSE) untuk detailnya.
