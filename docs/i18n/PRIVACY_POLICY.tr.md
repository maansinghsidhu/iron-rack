# IronRack — Gizlilik Politikası

**Son Güncelleme:** 2026-12-03 · **Paket Kimliği:** `io.appfactory.ironrack`

> **Diller:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | **Türkçe** | [العربية](PRIVACY_POLICY.ar.md)

## 1. Önce Çevrimdışı Depolama
Tüm antrenmanlar, setler, kişisel rekorlar, özel hareketler, özel programlar, mezosikluslar ve tercihler Android Room ve DataStore kullanılarak **%100 yerel olarak cihazınızda** saklanır. Temel antrenman özellikleri internet bağlantısı gerektirmez.

## 2. Sıfır Reklam & Sıfır İzleyici
IronRack **hiçbir reklam SDK'sı**, **hiçbir davranışsal analiz** ve **hiçbir üçüncü taraf izleme kütüphanesi** içermez. Antrenman verileriniz asla satılmaz veya paylaşılmaz.

## 3. Açık Kaynak Çevrimdışı Mod (`foss` Sürümü)
Açık kaynaklı `foss` sürümü (F-Droid, IzzyOnDroid ve GitHub Releases üzerinden dağıtılır) **sıfır ağ çağrısı** bildirir ve hiçbir Firebase veya Play Services bağımlılığı içermez. Tüm antrenman kayıtları ve yedekler yalnızca yerel cihaz depolamasında kalır.

## 4. İsteğe Bağlı Bulut Eşitleme (`play` Sürümü)
Hesapla giriş yapmak tamamen isteğe bağlıdır. Google Play sürümünde Google veya E-posta/Şifre ile giriş yapmayı seçerseniz, antrenman yedekleriniz ve antrenman tercihleriniz aktarım sırasında şifrelenir ve yalnızca kullanıcı kimliğinize özel olarak sınırlandırılmış izole bir IronRack Firestore çalışma alanında (`iron-rack`) saklanır. Tek dokunuşla çıkış yapabilir veya istediğiniz zaman **Ayarlar** üzerinden bulut hesabınızı ve eşitlenmiş yedeklerinizi kalıcı olarak silebilirsiniz.

Ayrıca Google Play'de IronRack Pro'ya geçip antrenman bloğu analizine dokunduğunuzda, ilerleme önerileri oluşturmak için yalnızca özet antrenman metrikleri (seans sayısı, hafta, ağırlık birimi, yorgunluk skoru — asla e-postanız değil) **Google Gemini (Firebase AI Logic)** servisine gönderilir; çevrimdışıyken yerel motor otomatik çalışır.

## 5. Yerel Depolama Kontrolü & Veri Taşınabilirliği
Verileriniz üzerinde her zaman tam kontrole sahipsiniz:
- Tüm günlüğünüzü istediğiniz zaman **Ayarlar** bölümünden JSON veya CSV olarak dışa aktarın (veya IronRack Pro'da AES-256-GCM şifreli yedek olarak).
- Kayıtlı antrenmanları etkilemeden geçici dışa aktarım önbellek dosyalarını tek dokunuşla temizleyin.
- Bulut hesabınızı ve eşitlenmiş yedeklerinizi doğrudan uygulama içinden veya [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack) üzerinden kalıcı olarak silin.

## 6. Resmi Yayıncı Politikası ve Bağlantılar
- Yayıncı Gizlilik Politikası: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Web Hesap ve Veri Silme: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Fitness & Antrenman Sorumluluk Reddi
IronRack bir antrenman günlüğü, halter plaka hesaplayıcısı ve artan yükleme aracıdır — tıbbi bir cihaz veya sertifikalı bir koçluk hizmeti **değildir**. Tahmini 1RM metrikleri ve yapay zeka koçluk önerileri yalnızca bilgilendirme amaçlıdır. Her zaman kendi sınırlarınız dahilinde ağırlık kaldırın ve kaldırmadan önce fiziksel halter plaka yükünü doğrulayın.
