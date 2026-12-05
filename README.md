# NovaTV Launcher

Android TV için gerçek bir ana ekran (launcher) uygulaması. Kotlin + Jetpack Compose.
HTML prototipindeki tüm simülasyonlar gerçek Android API'leriyle değiştirildi.

## Neler gerçek?

| Özellik | Nasıl çalışır |
|---|---|
| **Canlı TV (uydu/anten)** | Android TV Input Framework: `TvContract` ile kanallar okunur, `TvView` ile oynatılır. Kanal no tuşları, kanal ▲▼, EPG (şimdi/sırada), ses ve altyazı parça seçimi. |
| **HDMI / kaynaklar** | `TvInputManager` giriş listesi, HDMI passthrough |
| **Uydu taraması** | TV'nin kendi tuner kurulum sihirbazı (`TvInputInfo.createSetupIntent`) |
| **Hotspot** | `WifiManager.startLocalOnlyHotspot` – gerçek SSID/şifre |
| **Tüm ayarlar** | 30 ayar ekranına kısayol (Wi-Fi, ekran, ses, uygulamalar, geliştirici…) – üretici farkı için yedekli denemeler |
| **Sistem durumu** | Gerçek ağ (SSID, hız, TrafficStats), depolama/RAM, ses (AudioManager), Bluetooth eşleşmiş aygıtlar |
| **Bildirimler** | `NotificationListenerService` (izin gerekir) |
| **Uygulamalar** | Tüm Leanback/Launcher uygulamaları, banner, favoriler, sıralama, kaldır, uygulama bilgisi |
| **Arama** | Uygulama + ayar + kanal arama, sesli arama |
| **Hava durumu** | Open-Meteo (anahtarsız), yaklaşık konum ipwho.is |

## Yeni sürümde eklenenler

* Durum çubuğu: yanıp sönen **Canlı TV** noktası, **HDMI** kaynak seçici, arama, **telefondan gönder (QR)**, saat, ağ, bildirim, ayarlar
* Üç satır: **Favoriler / Widgetler / Tüm uygulamalar** – satırı yukarı/aşağı taşı, kart boyutunu Küçük/Orta/Büyük yap
* **Widget seçici** (+ ekle/çıkar) ve **Şimdi çalıyor** (gerçek medya oturumu, oynat/duraklat, ekolayzır)
* **4 tema**: Okyanus, Zümrüt, Nebula, Altın (Hızlı ayarlar içinde)
* **Radyal menü**: uygulamaya basılı tut → favori / kaldır / bilgi (durdur, dondur, veriyi temizle orada) / aç / taşı
* **Yatay ses çubuğu** (kumanda ses tuşları) ve üstte yüzen **bildirim kartı**
* **QR ile gönder**: telefonla QR okut → link gönder ya da APK yükle (TV'de kurulumu onayla)
* **APK kur**: USB / depolamadan dosya seç
* Kanal listesinde **EPG**: her kanalın şu anki programı ve ilerleme çubuğu

Prototipte olup Android'in izin vermediği için **yer almayanlar**: kumanda pil/çaldırma/tuş haritalama,
parlaklık, gece ışığı, ekranı kapatma, güç menüsü, otomasyonlar, kullanıcı profilleri, PiP, sessiz video önizleme.

## GitHub'da derleme

1. Bu klasörü bir GitHub deposuna yükle (`main` dalı).
2. **Actions** sekmesi → "Build NovaTV APK" otomatik çalışır (≈5 dk).
3. Bittiğinde **Artifacts → NovaTV-apk** içinden `app-debug.apk` indir.
4. `v1.0.0` gibi bir etiket (tag) atarsan APK **Releases** altına da eklenir.

Yerelde: `gradle assembleDebug` (Gradle 8.10+, JDK 17).

## TV'ye kurulum

```
adb connect TV_IP:5555
adb install -r app-debug.apk
adb shell cmd package set-home-activity com.novatv.launcher/.MainActivity
```
Ya da TV'de *Ayarlar → Uygulamalar → Varsayılan uygulamalar → Ana ekran*.
Bazı Google TV sürümleri ana ekranı değiştirmeye izin vermez; o durumda NovaTV uygulama listesinden de açılır.

## Bildirim erişimi (Android TV'de ayar ekranı olmayabilir)

```
adb shell cmd notification allow_listener com.novatv.launcher/com.novatv.launcher.data.NovaNotificationListener
```

## Dürüst sınırlar (Android'in kuralları)

* **Uydu kanalları**: Launcher tuner'i kendisi sürmez. TV'nizin DVB-S tuner'ı Android TV girişi (TIF) olarak
  sunuyorsa ve kanal taraması yapıldıysa kanallar görünür. `READ_EPG_DATA` izni bazı cihazlarda yalnızca
  sistem uygulamalarına verilir; o durumda ekran, taramayı/sistem Canlı TV uygulamasını açan yedek düğmeler sunar.
* **Hotspot**: Üçüncü taraf uygulamalar yalnızca *yerel* hotspot açabilir (internet paylaşmaz). İnternet paylaşan
  hotspot için "İnternet paylaşan hotspot (sistem)" düğmesi cihazın kendi ayar ekranını açar. Bazı cihazlar Wi-Fi'ye
  bağlıyken hotspot'a izin vermez (Ethernet kullanın).
* **System UI**: Launcher, sistemin durum çubuğunu/ses panelini değiştiremez; NovaTV kendi üst çubuğunda gerçek
  verileri gösterir. Güç menüsü, parlaklık, ambilight gibi sistem yetkisi isteyen prototip öğeleri kaldırıldı.
* Bu proje sandbox'ta derlenemedi (ağ yok); ilk CI çalıştırmasında küçük bir derleme hatası çıkarsa log'u paylaşın.
