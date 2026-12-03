# Elektrikçi Cep Aracı ⚡

Sahadaki elektrik / otomasyon mühendisi için **tamamen offline** çalışan Android uygulaması.
İnternet izni yoktur; tüm hesaplar ve veriler APK'nın içindedir.

<p align="center">
  <img src="docs/screenshots/01-ana-ekran.png" width="200" alt="Ana ekran">
  <img src="docs/screenshots/04-motor-ariza-teshisi.png" width="200" alt="Motor arıza teşhisi">
  <img src="docs/screenshots/03-kablo-kesiti.png" width="200" alt="Kablo kesiti">
  <img src="docs/screenshots/08-plc-haberlesme-koyu.png" width="200" alt="PLC ve haberleşme (koyu tema)">
</p>

17 araç, 5 kategori. Her hesabın altında formül ve standart maddesi gösterilir.

| Kategori | Araç | Dayanak |
|---|---|---|
| **Hesaplar** | Kablo kesiti: ısıl kriter + gerilim düşümü, sıcaklık/gruplama katsayıları | IEC 60364-5-52 Ek B |
| | Gerilim düşümü: 1~ / 3~, Cu / Al, R + X | IEC 60364-5-52 Ek G |
| | Kısa devre + MCB/MCCB seçimi, ısıl dayanım (k²S² ≥ I²t) | IEC 60909, IEC 60898-1, IEC 60947-2 |
| | Trafo seçimi: kVA, yüklenme oranı, anma akımları, AG Isc | IEC 60076-1, IEC 60076-5 |
| | Kompanzasyon: Qc, µF, reaktif oran kontrolü | Qc = P·(tanφ1 − tanφ2) |
| | Topraklama: çubuk, şerit, TT, TN (Zs) | IEC 60364-4-41 |
| **Motor & Sürücü** | Motor akımı; DOL / yıldız-üçgen / VFD için kontaktör, termik, sürücü | IEC 60947-4-1 |
| | Motor arıza teşhisi: 7 belirti, 26 neden + gerilim dengesizliği ve güç düşürme | NEMA MG 1 14.36, IEC 60034-1/-26 |
| | ACS580/880 devreye alma: 48 parametre, aranabilir | ABB firmware kılavuzları (doğrulanmadı) |
| | ABB arıza kodları: ACS580 / ACS880, 86 kod, favoriler | ABB firmware kılavuzları (doğrulanmadı) |
| **Otomasyon** | 4–20 mA ölçek: PLC ham değer, karekök, NAMUR NE 43, döngü yükü | IEC 60381-1, NE 43 |
| | PLC & haberleşme: S7 veri tipleri, Modbus CRC/adres/float, Profibus, Profinet | Modbus spesifikasyonları, PI kılavuzları |
| **Bakım & Güvenlik** | İzolasyon direnci: PI, DAR, 40 °C düzeltme, kabul sınırları | IEEE 43-2013, IEC 60364-6 |
| | Kontrol listeleri: 5 güvenlik kuralı, LOTO, pano bakımı, motor devreye alma (PDF) | EN 50110-1, OSHA 1910.147 |
| | SAP PM kopya kâğıdı: IW21, IE02, IE4N, IW31/32, MM01, CV01N… | Standart SAP PM akışı |
| **Başvuru** | Birim çevirici: kW↔HP, AWG↔mm², direnç renk kodu | IEC 60062, ASTM B258 |
| | IP / IK / kablo ve buton renkleri | IEC 60529, IEC 62262, IEC 60445, IEC 60204-1 |

Ayrıca: hesap geçmişi, paylaşma ve PDF rapor, karanlık tema, Türkçe / İngilizce arayüz.

## APK indir
Her `main` push'unda GitHub Actions debug APK üretir:
**Releases → "Son debug APK"** (`debug-latest`). Telefonda "bilinmeyen kaynaklardan yükleme" izni gerekir.

## Mimari
```mermaid
flowchart LR
  subgraph app["app · Jetpack Compose (Material 3)"]
    UI["Ekranlar<br/>Kategori + arama + alt gezinme"]
    ST["AppState<br/>geçmiş, favori, tema, dil, PDF"]
  end
  subgraph core["core · saf Kotlin/JVM (Android'e bağımsız)"]
    CALC["calc/<br/>Kablo, kısa devre, trafo, Megger,<br/>Modbus CRC, 4–20 mA…"]
    DATA["data/ + resources/data/*.json<br/>ABB kodları, parametreler, SAP PM,<br/>arıza teşhisi, kontrol listeleri"]
    TEST["JUnit testleri<br/>(standart örnekleriyle)"]
  end
  UI --> CALC
  UI --> DATA
  UI --> ST
  TEST -.-> CALC
  TEST -.-> DATA
  CI["GitHub Actions"] -->|test + APK + AAB<br/>+ ekran görüntüleri| app
```
- Hesap motoru (`core`) Android'den bağımsızdır; SDK olmadan test edilir. Her hesap formül ve standart maddesiyle (`References`) belgelenir.
- Veriler JSON'dadır: yeni arıza kodu veya parametre eklemek kod değişikliği gerektirmez.
- Her kayıtta `source` ve doğrulama alanı vardır. Kılavuzla birebir karşılaştırılmamış kayıtlar uygulamada **"Doğrulanmadı"** etiketiyle gösterilir; uydurma veri eklenmez.
- Yeni araç eklemek: `core`'a hesap + test, `app`'e ekran, `Tool` enum'una kategoriyle bir satır.
- Ekran görüntüleri Robolectric + Roborazzi ile CI'da üretilir (`ScreenshotTest`, `docs/screenshots/`).

## Geliştirme
```bash
./gradlew :core:test            # hesap motoru testleri (Android SDK gerekmez: -PcoreOnly)
./gradlew :app:assembleDebug    # APK (Android SDK gerekir)
./gradlew :app:testDebugUnitTest --tests '*ScreenshotTest*'   # ekran görüntüleri → app/build/screenshots
```

## Doğrulama durumu
- [x] Akım tabloları bağımsız kaynakla çapraz kontrol (`AmpacityCrossCheckTest`): C-PVC-3, sıcaklık ve gruplama birebir; diğer sütunlar C.52.1 ile %3,1 içinde
- [ ] Akım tablolarının basılı standart ile satır satır kontrolü (özellikle 300 mm²)
- [ ] ABB kodları ve devreye alma parametreleri resmi kılavuzla kontrol, `verified=true`
- [ ] NEMA MG 1 Şekil 14-1 güç düşürme katsayıları basılı standartla kontrol
- [ ] EPDK reaktif sınırları (%20 / %15) güncel mevzuatla kontrol

> Bu uygulama ön boyutlandırma ve saha hızlı başvuru aracıdır; proje onayı, ölçüm ve
> yetkili mühendis kararı yerine geçmez.

## Play yayını (imzalı AAB)
Adım adım rehber, form cevapları ve mağaza görselleri: [`docs/play-store/YUKLEME-REHBERI.md`](docs/play-store/YUKLEME-REHBERI.md).

Kısaca:
1. Secrets'a `KEYSTORE_PASSWORD` ekle.
2. Actions → **Yükleme anahtarı + ilk AAB (bir kez)** → ilk imzalı AAB ile birlikte artifact'ten `upload.jks`'yi yedekle, `.b64.txt` içeriğini `KEYSTORE_BASE64` secret'ı yap.
3. Actions → **Release (Play)** (ya da `v*` etiketi) → `elektrikci-cep.aab` Play Console'a yüklenir.
