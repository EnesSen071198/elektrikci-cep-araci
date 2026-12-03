# Elektrikçi Cep Aracı ⚡

Sahadaki elektrik / otomasyon mühendisi için **tamamen offline** çalışan Android uygulaması.
İnternet izni yoktur; tüm hesaplar ve veriler APK'nın içindedir.

| Modül | İçerik | Dayanak |
|---|---|---|
| Kablo kesiti (Cable sizing) | Isıl kriter (Ib ≤ In ≤ Iz) + gerilim düşümü, sıcaklık ve gruplama katsayıları | IEC 60364-5-52 Ek B (TS HD 60364-5-52) |
| Gerilim düşümü (Voltage drop) | 1~ / 3~, Cu / Al, R + X bileşeni | IEC 60364-5-52 Ek G |
| Motor nominal akımı (Rated current) | η ve cos φ ile, DOL ve yıldız-üçgen kalkış akımı | I = P / (√3·U·η·cosφ) |
| Kompanzasyon (Power factor) | Qc, faz başına µF, kondansatör akımı, fatura reaktif oran kontrolü | Qc = P·(tanφ1 − tanφ2) |
| Topraklama (Earthing) | Çubuk (Dwight), şerit, TT (RA·IΔn ≤ 50 V), TN (Zs ≤ U0/Ia) | IEC 60364-4-41 |
| ABB arıza kodları | ACS580 / ACS880 86 fault kodu, Türkçe neden + yapılacak, kaynak sayfası | ABB firmware kılavuzları |
| SAP PM kopya kâğıdı | IW21, IW22/23, IE02, IE4N, IW31, IW32, IW41, IW28/38, MM01, CV01N/CV02N | Standart SAP PM akışı |

## APK indir
Her `main` push'unda GitHub Actions debug APK üretir:
**Releases → "Son debug APK"** (`debug-latest`). Telefonda "bilinmeyen kaynaklardan yükleme" izni gerekir.

## Mimari
```
core/   Saf Kotlin (JVM) – hesap motoru + JSON veri + birim testleri (Android'e bağımlı değil)
app/    Jetpack Compose arayüzü (Material 3), core'u kullanır
```
- Hesaplar `core/src/main/kotlin/.../calc` altında, her biri formül ve standart maddesiyle belgelenmiştir.
- Veri `core/src/main/resources/data/*.json` – yeni arıza kodu eklemek kod değişikliği gerektirmez.
- Her arıza kaydında `source` (kılavuz + sayfa) ve `verified` alanı vardır. Kılavuzla birebir
  karşılaştırılmamış kayıtlar uygulamada **"Doğrulanmadı"** etiketiyle gösterilir. Uydurma kod eklenmez.

## Geliştirme
```bash
./gradlew :core:test            # hesap motoru testleri (Android SDK gerekmez: -PcoreOnly)
./gradlew :app:assembleDebug    # APK (Android SDK gerekir)
```

## Doğrulama durumu
- [x] Akım tabloları bağımsız kaynakla çapraz kontrol (`AmpacityCrossCheckTest`): C-PVC-3, sıcaklık ve gruplama birebir; diğer sütunlar C.52.1 ile %3,1 içinde
- [ ] Akım tablolarının basılı standart ile satır satır kontrolü (özellikle 300 mm²)
- [ ] ABB kodları resmi 3AXD belge numaralı kılavuzla kontrol, `verified=true`
- [ ] EPDK reaktif sınırları (%20 / %15) güncel mevzuatla kontrol

> Bu uygulama ön boyutlandırma ve saha hızlı başvuru aracıdır; proje onayı, ölçüm ve
> yetkili mühendis kararı yerine geçmez.

## Play yayını (imzalı AAB)
Adım adım rehber, form cevapları ve mağaza görselleri: [`docs/play-store/YUKLEME-REHBERI.md`](docs/play-store/YUKLEME-REHBERI.md).

Kısaca:
1. Secrets'a `KEYSTORE_PASSWORD` ekle.
2. Actions → **Yükleme anahtarı + ilk AAB (bir kez)** → ilk imzalı AAB ile birlikte artifact'ten `upload.jks`'yi yedekle, `.b64.txt` içeriğini `KEYSTORE_BASE64` secret'ı yap.
3. Actions → **Release (Play)** (ya da `v*` etiketi) → `elektrikci-cep.aab` Play Console'a yüklenir.
