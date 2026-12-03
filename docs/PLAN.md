# Teknik Plan

## 1. Stack seçimi: Kotlin + Jetpack Compose
| Kriter | Kotlin/Compose | Flutter |
|---|---|---|
| Play Store, tek platform (Android) | Yerel, en küçük APK | iOS da gelir ama gereksiz |
| Mülakatta anlatılabilirlik | Android'in resmi yolu, Kotlin PLC/SCADA tarafındaki C#/Java bilgisine yakın | Dart ayrı dil |
| Hesap motorunu test etme | `core` saf JVM modülü, JUnit ile SDK'sız test | Mümkün |
**Karar:** Kotlin + Compose, iki modül (`core` saf Kotlin, `app` UI).

## 2. Offline veri yapısı
- Hesaplar: saf fonksiyonlar (`object` + `Input`/`Result` data class). Durum yok, test kolay.
- Referans veri: `core/src/main/resources/data/*.json`, `kotlinx.serialization` ile okunur, APK'ya gömülü.
- Her kayıtta `source` + `verified`. Doğrulanmamış veri UI'da uyarıyla gösterilir.
- İleride kullanıcı notları / favoriler gerekirse: Room (SQLite) veya DataStore.

## 3. Formüller ve standartlar
| Hesap | Formül | Standart |
|---|---|---|
| Kablo kesiti | Ib ≤ In ≤ Iz, Iz = I_tablo·k_T·k_G | IEC 60364-5-52 Tablo B.52.2–5, B.52.10–12, B.52.14, B.52.17 |
| Gerilim düşümü | u = b(ρ1·L/S·cosφ + λL·sinφ)·Ib, ρ1 = 1,25·ρ20, λ = 0,08 mΩ/m | IEC 60364-5-52 Ek G |
| Motor akımı | I = P/(√3·U·η·cosφ) | — |
| Kompanzasyon | Qc = P(tanφ1 − tanφ2), C_Δ = Qc/(3ωU²) | — ; TR sınırları EPDK |
| Topraklama | Çubuk R = ρ/(2πL)(ln(8L/d) − 1); TT RA·IΔn ≤ 50 V; TN Zs·Ia ≤ U0 | IEC 60364-4-41 411.4 / 411.5 |

## 4. Yol haritası
1. **v0.1 (bu sürüm):** 5 hesap modülü + ABB kodları + SAP PM, CI'da test + APK.
2. **v0.2:** Kısa devre ısıl dayanımı (k²S² ≥ I²t), Al kablo tabloları, gömülü (D yöntemi) kablolar.
3. **v0.3:** ACS580 uyarı (A-xxxx) kodları, ACS880 kalan kodlar; tüm kayıtları resmi kılavuzla doğrula.
4. **Play yayını:** release imzalama anahtarı, gizlilik politikası (veri toplanmıyor), ekran görüntüleri, AAB.
