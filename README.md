# DUBAI PlayKit — Your Pocket Game Toolkit

Çevrimdışı çalışan, 22 oyun aracı içeren Android uygulaması (Kotlin + Jetpack Compose). Türkçe ve İngilizce (telefon diline göre). Google AdMob reklamlı (alt banner + ara sıra tam ekran).

## Araçlar (22)
Şans: şişe çevirme, yazı tura, renk çarkı, isim çarkı, rastgele sayı, evet/hayır, harf seçici.
Masa: zar, çok yüzlü zar, iskambil, domino, XOX. Parti: taş-kâğıt-makas, gizli seçim, tek-çift/parmak, rastgele görev.
Oyuncular: puan sayacı, takım oluşturucu, sıralayıcı, eşleştirme. Zamanlayıcı: kum saati geri sayım. Kendi oyununu oluştur.

## Teknik bilgiler
- Uygulama kimliği: `com.dubaiplaykit.app` — sürüm 1.1.0 (versionCode her derlemede otomatik artar)
- minSdk 26 (Android 8.0), targetSdk/compileSdk 36 (Google Play kuralı)
- İzin: yalnızca internet (reklamlar için). Araçlar internetsiz çalışır; veriler cihazda (SharedPreferences).
- İki dil: `app/src/main/java/com/dubaiplaykit/app/i18n/Lang.kt` → `loc("Türkçe", "English")`.
- Reklam: `ads/Ads.kt` (Google onay formu UMP + AdMob). Kimlikler `app/build.gradle.kts` içinde; şu an Google TEST kimlikleri.
- Gizlilik politikası: `docs/privacy.html` (GitHub Pages).

## Derleme (GitHub Actions)
Her push'ta `.github/workflows/build.yml` çalışır: test + `DUBAI-PlayKit.apk` (telefona kurmak için) + `DUBAI-PlayKit-play.aab` (Play Console'a yüklemek için).
main dalında Releases sayfasına da konur.
Play imzası GitHub Secrets'tan gelir: `UPLOAD_KEYSTORE_BASE64`, `UPLOAD_STORE_PASSWORD`, `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD`.
