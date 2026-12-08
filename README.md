# Nova Launcher — Android TV Launcher APK

Gerçek bir **Android TV launcher** uygulaması. HOME + LEANBACK_LAUNCHER intent filter'ları
sayesinde Android TV'de "varsayılan ana ekran" olarak seçilebilir.

Arayüz WebView içinde çalışır (tüm CSS/JS/iikonlar gömülü, internet gerekmez), kumanda
tuşları native katmandan JS'e aktarılır ve cihazda kurulu olan gerçek uygulamalar
JavaScript köprüsü üzerinden listelenip başlatılır.

## Kurulum

```bash
adb install -r NovaLauncher.apk
```

Ya da APK dosyasını TV'ye atıp dosya yöneticisiyle açın (bilinmeyen kaynak izni gerekir).

**Varsayılan launcher yapmak:** Android TV → Ayarlar → Uygulamalar → Varsayılan uygulamalar →
Ana ekran uygulaması → **Nova Launcher**.

## Derleme

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease      # app/build/outputs/apk/release/app-release.apk
```

Gereken: JDK 17, Android SDK (compileSdk 34). `local.properties` içinde SDK yolunu gösterin:

```
sdk.dir=/path/to/Android/sdk
```

### Arayüzü değiştirmek

Web arayüzü `web/` klasöründedir (index.html + styles.css + js/). Değişiklikten sonra:

```bash
python3 build-web.py     # web/ -> app/src/main/assets/index.html (tek dosya)
./gradlew assembleDebug
```

## Mimari

| Katman | Dosya | Görev |
| --- | --- | --- |
| Native | `MainActivity.java` | WebView kurulumu, immersive tam ekran, kumanda tuşu yönlendirme, geri tuşu yönetimi |
| Köprü | `LauncherBridge.java` | Kurulu uygulamaları listeler, uygulama başlatır, sistem ayarlarını açar |
| Web | `web/js/core.js` | Odak motoru (uzamsal navigasyon), tema motoru, durum, render |
| Web | `web/js/features.js` | Canlı TV/EPG, arama, sesli arama, ayarlar, PiP, QR, kumanda |

**Tus yonlendirme.** `dispatchKeyEvent` DPAD/OK/MENU/MEDIA tuşlarını yakalar ve
`window.__novaKey('ArrowRight')` gibi bir çağrıyla JS katmanına aktarır; JS tarafında
gerçek bir `KeyboardEvent` üretilir, böylece tarayıcıdaki davranışla birebir aynıdır.
Geri tuşu `window.__novaBack()` ile önce açık katmanı kapatır, katman yoksa uygulamayı
arkaya alır.

**Uygulama listesi.** `LauncherBridge.getInstalledApps()` cihazdaki launcher uygulamalarını
paket adı ve etiketle döndürür; web katmanı bunları "Cihaz Uygulamaları" başlığı altında
gösterir ve tıklandığında `launchApp(pkg)` ile gerçek uygulamayı başlatır.

**İzinler.** Uygulama listesi için `<queries>` bildirimi kullanılır (Android 11+ paket
görünürlüğü); `QUERY_ALL_PACKAGES` izni gerekmez.

## Min SDK / hedef

- minSdk 21 (Android 5.0) · targetSdk 34 (Android 14) · compileSdk 34
- AndroidX yok: yalnızca framework API'leri → küçük ve hızlı APK
- İmza: debug anahtarı (release de debug ile imzalanır, doğrudan kurulabilir)

## Lisans

MIT