# IronRack — Kebijakan Privasi

**Terakhir Diperbarui:** 2026-12-03 · **ID Paket:** `io.appfactory.ironrack`

> **Bahasa:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | **Bahasa Indonesia** | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Penyimpanan Offline-First
Semua latihan, set, rekor pribadi, gerakan kustom, rutinitas kustom, mesosiklus, dan preferensi disimpan **100% secara lokal di perangkat Anda** menggunakan Android Room dan DataStore. Fitur latihan inti tidak memerlukan koneksi internet sama sekali.

## 2. Tanpa Iklan & Tanpa Pelacak
IronRack **tidak mengandung SDK iklan**, **tidak melakukan analitik perilaku**, dan **tidak menggunakan pustaka pelacakan pihak ketiga**. Data latihan Anda tidak pernah dijual atau dibagikan.

## 3. Mode Offline Sumber Terbuka (Varian `foss`)
Versi sumber terbuka `foss` (didistribusikan di F-Droid, IzzyOnDroid, dan GitHub Releases) mendeklarasikan **nol panggilan jaringan** dan tanpa dependensi Firebase maupun Play Services. Semua catatan latihan dan cadangan tetap tersimpan secara eksklusif di penyimpanan lokal perangkat.

## 4. Sinkronisasi Cloud Opsional (Varian `play`)
Masuk akun bersifat sepenuhnya opsional. Jika Anda memilih untuk masuk dengan Google atau Email/Kata Sandi di versi Google Play, cadangan latihan dan preferensi latihan Anda dienkripsi saat transmisi dan disimpan di ruang kerja Firestore IronRack terisolasi (`iron-rack`) yang dibatasi secara ketat pada ID pengguna Anda. Anda dapat keluar dengan satu ketukan atau menghapus permanen akun cloud dan cadangan tersinkron kapan saja melalui **Setelan**.

Selain itu, jika Anda beralih ke IronRack Pro di Google Play dan mengetuk analisis blok latihan, aplikasi mengirim ringkasan singkat latihan (jumlah sesi, minggu mesosiklus, unit beban, skor kelelahan — tidak pernah email Anda) ke **Google Gemini (Firebase AI Logic)** untuk saran progresi; saat offline, mesin heuristik lokal berjalan otomatis.

## 5. Kontrol Penyimpanan Lokal & Portabilitas Data
Anda memiliki kendali penuh atas data Anda setiap saat:
- Ekspor seluruh catatan latihan Anda ke JSON atau CSV kapan saja dari **Setelan** (atau cadangan terenkripsi AES-256-GCM di IronRack Pro).
- Bersihkan file cache ekspor sementara dengan satu ketukan tanpa memengaruhi latihan yang tersimpan.
- Hapus permanen akun cloud dan cadangan tersinkron Anda langsung di dalam aplikasi atau melalui [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Kebijakan Resmi Penerbit & Tautan
- Kebijakan Privasi Penerbit: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Penghapusan Akun & Data Web: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Penafian Kebugaran & Latihan
IronRack adalah catatan latihan, kalkulator pelat barbel, dan utilitas beban progresif — **bukan** perangkat medis atau layanan kepelatihan bersertifikat. Estimasi metrik 1RM dan saran pelatih AI hanya bersifat informasi. Selalu berlatih sesuai kemampuan Anda dan periksa beban pelat fisik pada barbel sebelum mengangkat.
