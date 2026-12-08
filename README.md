# GizliGuclerClient — Fabric istemci modu (Minecraft 1.21.11 / Java 21)

Gizli Güçler Paper eklentisi için küçük yardımcı mod. **Oyun kurallarını belirlemez**: yeteneğin çalışıp çalışmayacağına yalnızca Paper sunucusu karar verir.

## Ne yapar
- **Z / X / G** tuşlarını algılar -> 1. / 2. / 3. normal yetenek isteğini sunucuya gönderir. Ultimate'in tuşu yoktur (otomatiktir).
- Tuşlar **Ayarlar > Tuşlar > "Gizli Güçler"** bölümünden değiştirilebilir (varsayılan Z, X, G).
- Ekranın **sağ alt köşesinde** küçük HUD: güç adı, her yeteneğin tuşu/adı, kalan bekleme süresi ("HAZIR" veya saniye), ultimate durumu. Yalnızca **kendi** gücünü gösterir.
- Sunucuya girince "mod yüklü" bilgisini plugin'e iletir; sunucuda plugin yoksa hiçbir şey göndermez.

## Gereksinimler (oyuncu bilgisayarı)
- Minecraft Java **1.21.11**
- **Fabric Loader 0.20.1 veya üstü** (https://fabricmc.net/use/installer/)
- **Fabric API 0.141.7+1.21.11 veya üstü** (Modrinth/CurseForge'dan "Fabric API", 1.21.11 sürümü) — **mods klasörüne ayrıca atılmalı**
- Java 21

## Kurulum (oyuncu)
1. Fabric Loader'ı 1.21.11 için kur (Installer -> Minecraft 1.21.11 -> Install).
2. Fabric API jar'ını `%appdata%\.minecraft\mods` klasörüne at.
3. `GizliGuclerClient.jar` dosyasını aynı `mods` klasörüne at.
4. Minecraft launcher'da "fabric-loader-1.21.11" profilini seçip oyunu aç, sunucuya gir.

## Derleme
`./gradlew build` (Windows: `gradlew.bat build`) -> `build/libs/GizliGuclerClient.jar`
(İlk derleme Minecraft ve Fabric dosyalarını indirir; internet gerekir.)

## Kod yapısı (`src/client/java/com/gizliguc/client`)
- `GizliGuclerClient` — giriş noktası: kanal kaydı, tuşlar, HELLO, HUD kaydı
- `GizliPayload` — "gizliguc:main" kanalı için ham bayt yükü
- `Wire` — paket biçimi (Minecraft'a bağımlı değil; plugin'deki `ModProtocol` ile birebir aynı)
- `ClientState` — son sunucu durumu ve yerel geri sayım
- `GizliHud` — HUD çizimi
