# IronRack 🏋️‍♂️⚙️

> **Diller:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | **Türkçe** | [العربية](README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](../../LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()

**IronRack**; mutlak gizliliğe ve sıfır abonelik duvarına önem veren kuvvet sporcuları için tasarlanmış, önce çevrimdışı (offline-first) çalışan seçkin bir spor salonu antrenman günlüğü, artan yükleme (progressive overload) takipçisi ve etkileşimli görsel halter plaka hesaplayıcısıdır. Strong ve Hevy için en iyi açık kaynaklı alternatif olarak geliştirilen IronRack, hesap gerektirmez, %100 çevrimdışı çalışır ve ham bir endüstriyel estetik sunar.

---

## 🎨 Tasarım Kimliği: Dövme Demir & Tebeşir Tahtası
IronRack, sıradan fitness SaaS tasarımlarından özgün bir estetikle ayrılır:
- **Yüzeyler**: Ham dökme demir grafit (`#131518`) ve tebeşir-keten (`#F5F3EE`) tipografi uyumu.
- **Vurgular**: Uluslararası yarışma plakası renk kodlaması (25kg kızıl `#DC2626`, 20kg kobalt `#2563EB`, 15kg altın `#EAB308`, 10kg zümrüt `#16A34A`).
- **Tipografi**: Sıkıştırılmış endüstriyel **Barlow Condensed** başlıklar ve tablo hizalı **JetBrains Mono** ağırlık göstergeleri.
- **Süper Güç**: Etkileşimli Canvas Halter Plaka Yükleme Görselleştiricisi.

---

## ✨ Özellikler

### Ücretsiz Seviye (%100 Çevrimdışı, Sıfır Reklam, Sıfır Abonelik)
- **Sınırsız Antrenman Kaydı**: Setleri, tekrarları, ağırlığı, RPE (Algılanan Zorluk Derecesi) ve RIR değerlerini süperset desteğiyle takip edin.
- **Görsel Halter Plaka Hesaplayıcı**: kg ve lb plakalar, özel bar ağırlıkları ve kesirli kilitler için etkileşimli canvas bar görselleştiricisi.
- **Çevrimdışı Hareket Kütüphanesi**: Kas grubuna göre düzenlenmiş 120+ hazır hareket ve başlangıç programları (PPL, Üst/Alt, 5x5).
- **Otomatik PR & 1RM**: Gerçek zamanlı kişisel rekor algılama ve tahmini 1-Tekrar Maksimum hesaplamaları (Epley, Brzycki, Lombardi).
- **Dinlenme Sayacı Paketi**: Hızlı Ayarlar kutucuğu kısayolu ve canlı ön plan bildirim geri sayımı (`+30sn` / `Atla`) içeren dahili dinlenme sayacı.
- **Veri Özgürlüğü**: Tam çevrimdışı JSON ve CSV yedekleme dışa/içe aktarımı.

### Pro Seviye (IronRack Pro)
- **Mezosiklus & Periyotlama Planlayıcı**: Otomatik hesaplanan artan yükleme hedefleri ve deload haftalarıyla çok haftalı antrenman blokları.
- **Hacim Isı Haritası & Analizler**: Derinlemesine haftalık kas grubu hacim dengesi ve yorgunluk takibi.
- **Özel Plaka Envanteri & Isınma Oluşturucu**: Salonunuzun tam plaka envanterini yapılandırın ve tam plaka yükleriyle ısınma setleri oluşturun.
- **Yapay Zeka Mezosiklus Koçu**: Akıllı ağırlık ve tekrar artışları önermek için hacmi, RPE eğilimlerini ve PR platolarını analiz eder.
- **Şifreli Yedeklemeler & PDF Antrenman Raporları**.

---

## 🛠️ Çift Sürüm (`foss` vs `play`)
- **`foss`**: %100 açık kaynak, sıfır analiz/izleyici, sıfır Firebase/Play Services bağımlılığı, F-Droid & GitHub Releases için tekrarlanabilir APK.
- **`play`**: İsteğe bağlı Google OAuth (Credential Manager), Firebase Bulut Eşitleme ve Firebase AI Logic üzerinden YZ Koçluğu destekleyen Google Play AAB sürümü.

---

## 🚀 Derleme ve Test

### Gereksinimler
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### Derleme Komutları
```bash
# FOSS Debug APK Derle
./gradlew assembleFossDebug

# FOSS Release APK Derle (Tekrarlanabilir)
./gradlew assembleFossRelease

# JVM Birim & Robolectric Testlerini Çalıştır
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Gizlilik Garantisi
IronRack'te **bulut zorunluluğu yok**, **telemetri yok** ve **üçüncü taraf reklam SDK'ları yok**. Antrenmanlarınız yalnızca size aittir.

---

## 📄 Lisans
MIT Lisansı altında lisanslanmıştır — ayrıntılar için [LICENSE](../../LICENSE) dosyasına bakın.
