package io.github.enessen.cepelektrik.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class Lang { TR, EN }

val LocalLang = staticCompositionLocalOf { Lang.TR }

/**
 * Basit çeviri katmanı: Türkçe metin anahtardır. İngilizce seçiliyse sözlükte karşılığı varsa
 * o gösterilir, yoksa Türkçe kalır (veri içeriği — ABB açıklamaları, SAP adımları — Türkçedir).
 */
@Composable
fun tx(tr: String): String = if (LocalLang.current == Lang.EN) EN[tr] ?: tr else tr

private val EN: Map<String, String> = mapOf(
    // Ana ekran / araçlar
    "Elektrikçi Cep" to "Electrician's Pocket",
    "Kablo Kesiti" to "Cable Sizing", "Cable sizing" to "IEC 60364-5-52",
    "Gerilim Düşümü" to "Voltage Drop", "Voltage drop" to "1~ / 3~, Cu / Al",
    "Kısa Devre & Şalter" to "Short Circuit & Breaker", "Isc, MCB / MCCB" to "Isc, MCB / MCCB",
    "Motor Akımı" to "Motor Current", "Motor rated current" to "Rated current, starters",
    "4–20 mA Ölçek" to "4–20 mA Scaling", "Scaling, PLC raw, NE 43" to "Scaling, PLC raw, NE 43",
    "Kompanzasyon" to "Power Factor", "Power factor (cos φ)" to "Capacitor kvar, cos φ",
    "Topraklama" to "Earthing", "Earthing / Zs" to "Rod, TT / TN loop",
    "Birim Çevirici" to "Unit Converter", "kW↔HP, AWG, renk kodu" to "kW↔HP, AWG, colour code",
    "IP / IK / Renkler" to "IP / IK / Colours", "Koruma sınıfı, kablo renkleri" to "Protection, wire colours",
    "ABB Arıza Kodları" to "ABB Fault Codes", "ACS580 / ACS880" to "ACS580 / ACS880",
    "SAP PM" to "SAP PM", "İşlem kodu kopya kâğıdı" to "Transaction cheat sheet",
    "Araçlar" to "Tools", "Geçmiş" to "History", "Araç ara: kablo, motor, 4–20…" to "Search tools: cable, motor, 4–20…",
    "Temizle" to "Clear", "Tümü" to "All", "Eşleşen araç yok." to "No matching tool.",
    "Hesaplar" to "Calculations", "Motor & Sürücü" to "Motors & Drives", "Otomasyon" to "Automation",
    "Bakım & Güvenlik" to "Maintenance & Safety", "Başvuru" to "Reference",
    "İzolasyon Direnci" to "Insulation Resistance", "Megger: PI, DAR, 40 °C düzeltme" to "Megger: PI, DAR, 40 °C correction",
    "Motor / sargı" to "Motor / winding", "Anma gerilimi" to "Rated voltage", "Test gerilimi" to "Test voltage",
    "Sargı tipi" to "Winding type", "Yalıtım sınıfı" to "Insulation class", "Sargı sıcaklığı" to "Winding temperature",
    "1 dakika ölçümü" to "1-minute reading", "Sonuç" to "Result", "Uygun" to "Pass", "Yetersiz" to "Insufficient",
    "Düşük: kurut / temizle, tekrar ölç" to "Low: dry / clean and re-test", "Saha sınıfı" to "Field rating",
    "Polarizasyon indeksi (PI)" to "Polarization index (PI)", "Dielektrik absorpsiyon oranı (DAR)" to "Dielectric absorption ratio (DAR)",
    "Tesisat devreleri (IEC 60364-6, Tablo 6.1)" to "Installation circuits (IEC 60364-6, Table 6.1)",
    "Kontrol Listeleri" to "Checklists", "LOTO, 5 kural, pano bakım" to "LOTO, 5 rules, panel upkeep", "Liste" to "List",
    "İlerleme" to "Progress", "Ekipman / pano no" to "Equipment / panel no", "Kontrol eden" to "Checked by",
    "Sıfırla" to "Reset", "PDF paylaş" to "Share PDF",
    "ACS580/880 Devreye Alma" to "ACS580/880 Commissioning", "Parametre rehberi: 99.xx, rampa, AI" to "Parameter guide: 99.xx, ramps, AI",
    "Parametre no veya ad (ör. 99.06, rampa)" to "Parameter no or name (e.g. 99.06, ramp)", "Yalnızca" to "Only",
    "Sonuç yok. Parametreyi sürücünün kendi kılavuzundan kontrol et." to "No result. Check the drive's own manual.",
    "PLC & Haberleşme" to "PLC & Fieldbus", "S7, Modbus CRC, Profibus, Profinet" to "S7, Modbus CRC, Profibus, Profinet",
    "Modbus araçları" to "Modbus tools", "Çerçeve baytları (hex, CRC hariç)" to "Frame bytes (hex, without CRC)", "Tam çerçeve" to "Full frame",
    "Register adresi" to "Register address", "Modicon adresi (ör. 40001, 300100)" to "Modicon address (e.g. 40001, 300100)",
    "Protokol adresi" to "Protocol address", "Tablo" to "Table", "Okuma fonksiyonu" to "Read function", "Yazma fonksiyonu" to "Write function",
    "İki register → 32 bit değer" to "Two registers → 32-bit value", "Register 1 (ondalık)" to "Register 1 (decimal)",
    "Register 2 (ondalık)" to "Register 2 (decimal)", "Word sırası" to "Word order",
    "Düşük word önce (CDAB)" to "Low word first (CDAB)", "Yüksek word önce (ABCD)" to "High word first (ABCD)",
    "Trafo Seçimi" to "Transformer Sizing", "kVA, yüklenme, Isc" to "kVA, loading, Isc", "Yük" to "Load",
    "Kurulu güç" to "Installed power", "Eşzamanlılık katsayısı" to "Demand factor", "Rezerv" to "Reserve",
    "Tek trafo yetmez" to "One transformer is not enough", "Yük gücü (S)" to "Load power (S)",
    "Rezervli gerekli güç" to "Required with reserve", "Yüklenme oranı" to "Loading",
    "Akımlar ve kısa devre" to "Currents and short circuit", "AG gerilimi" to "LV voltage", "OG gerilimi" to "MV voltage",
    "uk (boşsa IEC 60076-5 minimumu)" to "uk (blank = IEC 60076-5 minimum)", "AG anma akımı" to "LV rated current",
    "OG anma akımı" to "MV rated current", "AG kısa devre akımı (Isc)" to "LV short-circuit current (Isc)",
    "Motor Arıza Teşhisi" to "Motor Troubleshooting", "Belirti → neden → kontrol" to "Symptom → cause → check",
    "Belirti seç" to "Select symptom", "Gerilim dengesizliği" to "Voltage unbalance", "Güç düşürme katsayısı" to "Derating factor",
    "Değerlendirme" to "Assessment", "Uygun (≤ %1)" to "OK (≤ 1%)", "Motor gücü düşürülmeli" to "Derate the motor",
    "%5 üstü: çalıştırma önerilmez" to "Above 5%: operation not recommended", "Çözüm" to "Fix", "Kaynak" to "Source", "Kaynaklar" to "Sources",
    "Hesap Geçmişi" to "Calculation History", "Hesap geçmişi" to "Calculation history",
    "Ayarlar" to "Settings", "Geri" to "Back", "Kaydet" to "Save", "Paylaş" to "Share",
    "Geçmişe kaydedildi" to "Saved to history",
    // Ortak
    "Besleme" to "Supply", "Monofaze (1~)" to "Single-phase (1~)", "Trifaze (3~)" to "Three-phase (3~)",
    "İletken" to "Conductor", "Bakır (Cu)" to "Copper (Cu)", "Alüminyum (Al)" to "Aluminium (Al)",
    "Gerilim (hat)" to "Voltage (line)", "cos φ" to "cos φ", "Uzunluk" to "Length", "Kesit" to "Cross-section",
    "Hat uzunluğu (tek yön)" to "Run length (one way)", "Yalıtım" to "Insulation", "Yalıtım (Insulation)" to "Insulation",
    "Formül (Formula)" to "Formula", "Standart (Standard)" to "Standard", "Varsayımlar" to "Assumptions",
    "Yöntem" to "Method", "Yük tipi" to "Load type", "Eğri" to "Curve",
    // Kablo
    "Döşeme yöntemi (Installation method)" to "Installation method",
    "C – Duvar / delikli olmayan tava üzerinde" to "C – Clipped direct / unperforated tray",
    "E – Serbest havada, delikli tava / merdiven" to "E – Free air, perforated tray / ladder",
    "PVC (70 °C)" to "PVC (70 °C)", "XLPE / EPR (90 °C)" to "XLPE / EPR (90 °C)",
    "Tasarım akımı Ib (Design current)" to "Design current Ib", "Tasarım akımı Ib" to "Design current Ib",
    "Koruma anma akımı In (boş = Ib)" to "Device rating In (empty = Ib)",
    "Ortam sıcaklığı (Ambient)" to "Ambient temperature",
    "Aynı demetteki devre sayısı (Grouping)" to "Circuits in group",
    "İzin verilen gerilim düşümü" to "Allowed voltage drop",
    "Belirleyen kriter" to "Governing criterion", "Isıl kritere göre" to "By thermal criterion",
    "Tablo akımı" to "Table current", "k_sıcaklık × k_grup" to "k_temp × k_group", "Düzeltilmiş Iz" to "Corrected Iz",
    "Gerilim düşümü" to "Voltage drop",
    // Gerilim düşümü
    "Yük akımı Ib" to "Load current Ib", "Düşüm (hat)" to "Drop (line)", "Uç gerilimi" to "Receiving-end voltage",
    // Motor
    "Mil gücü (etiket)" to "Shaft power (nameplate)", "cos φ (etiket)" to "cos φ (nameplate)",
    "Verim η (etiket)" to "Efficiency η (nameplate)", "Şebekeden çekilen güç" to "Input power",
    "Görünür güç" to "Apparent power", "DOL kalkış (6–8×In)" to "DOL start (6–8×In)",
    "Yıldız-üçgen kalkış (≈1/3)" to "Star-delta start (≈1/3)",
    "Termik röle ayarı etiket akımına (In) göre yapılır, hesaplanan değere göre değil." to
        "Set the overload relay to the nameplate current, not the calculated value.",
    "Yol verme ve ekipman seçimi" to "Starting method and equipment",
    "Etiket akımı In (boş = hesaplanan)" to "Nameplate current In (empty = calculated)",
    "Direkt (DOL)" to "Direct-on-line (DOL)", "Yıldız-üçgen (Y-Δ)" to "Star-delta (Y-Δ)",
    "Hız kontrol cihazı (VFD)" to "Variable frequency drive (VFD)",
    "Normal (pompa, fan)" to "Normal duty (pump, fan)", "Ağır (konveyör, kırıcı, vinç)" to "Heavy duty (conveyor, crusher, hoist)",
    "Kalkış" to "Start", "Termik ayarı Ir" to "Overload setting Ir", "Kalkış akımı" to "Starting current",
    "Sürücü sürekli akımı" to "Drive continuous current",
    // Kompanzasyon
    "Kondansatör gücü" to "Capacitor bank size", "Aktif güç P" to "Active power P",
    "Mevcut cos φ1" to "Present cos φ1", "Hedef cos φ2" to "Target cos φ2",
    "Kondansatör bağlantısı" to "Capacitor connection", "Faz başına kapasite" to "Capacitance per phase",
    "Kondansatör hat akımı" to "Capacitor line current", "Reaktif oran önce → sonra" to "Reactive ratio before → after",
    "Görünür güç azalması" to "Apparent power reduction", "Sayaç / fatura kontrolü" to "Meter / bill check",
    "Aktif enerji" to "Active energy", "Endüktif reaktif enerji" to "Inductive reactive energy",
    "Ortalama cos φ" to "Average cos φ",
    "Harmonik yüklü panolarda (çok sayıda VFD) detuned / filtreli kompanzasyon gerekir; düz kondansatör rezonansa girebilir." to
        "With harmonic loads (many VFDs) use detuned / filtered banks; plain capacitors may resonate.",
    // Topraklama
    "Çubuk / şerit elektrot" to "Rod / strip electrode", "Toprak özdirenci ρ" to "Soil resistivity ρ",
    "Çubuk boyu L" to "Rod length L", "Çubuk çapı d" to "Rod diameter d", "Çubuk sayısı (aralık ≥ 2L)" to "Number of rods (spacing ≥ 2L)",
    "Paralel (ideal, alt sınır)" to "Parallel (ideal, lower bound)", "Şerit uzunluğu (opsiyonel)" to "Strip length (optional)",
    "TT sistemi: RA · IΔn ≤ 50 V" to "TT system: RA · IΔn ≤ 50 V", "Kaçak akım rölesi IΔn" to "RCD rating IΔn",
    "TN sistemi: Zs ≤ U0 / Ia" to "TN system: Zs ≤ U0 / Ia", "U0 (faz-nötr)" to "U0 (phase-neutral)",
    "MCB anma akımı In" to "MCB rating In", "MCB eğrisi" to "MCB curve", "Ölçülen Zs (opsiyonel)" to "Measured Zs (optional)",
    "Ia (ani açma)" to "Ia (instantaneous trip)",
    "Hesap ön boyutlandırma içindir; kabul için topraklama ölçer ile ölçüm şarttır." to
        "Pre-sizing only; acceptance requires measurement with an earth tester.",
    // Kısa devre
    "Kaynak (trafo)" to "Source (transformer)", "Trafo gücü Sn" to "Transformer rating Sn",
    "Kısa devre gerilimi uk" to "Short-circuit voltage uk", "Yük kayıpları Pk (opsiyonel)" to "Load losses Pk (optional)",
    "OG şebeke kısa devre gücü" to "MV network fault level", "Kablo (trafodan arıza noktasına)" to "Cable (transformer to fault point)",
    "Faz kesiti" to "Phase cross-section", "Paralel kablo sayısı" to "Parallel cables", "PE kesiti (TN min. hata için)" to "PE cross-section (TN min. fault)",
    "Trafo çıkışında Isc3" to "Isc3 at transformer", "ΣR / ΣX" to "ΣR / ΣX", "TN min. faz-PE hata akımı" to "TN min. phase-PE fault current",
    "Pk girilmedi: trafo direnci Rtr ≈ 0,3·Ztr varsayıldı." to "Pk not given: Rtr ≈ 0.3·Ztr assumed.",
    "Koruma cihazı seçimi (MCB / MCCB)" to "Protective device selection (MCB / MCCB)",
    "Kablo Iz (opsiyonel, Kablo Kesiti ekranından)" to "Cable Iz (optional, from Cable Sizing)",
    "Aydınlatma / rezistif" to "Lighting / resistive", "Genel / küçük motor" to "General / small motor",
    "Yüksek ani akım (trafo, büyük motor)" to "High inrush (transformer, large motor)",
    "Gereken kesme kapasitesi" to "Required breaking capacity", "Kısa devre ısıl dayanımı" to "Short-circuit thermal withstand",
    "Açma süresi t" to "Disconnection time t",
    "MCB'ler genelde 10 ms altında açar; MCCB'de üretici I²t eğrisini kullan." to
        "MCBs usually clear in < 10 ms; for MCCBs use the manufacturer's I²t curve.",
    // Analog
    "Ölçüm aralığı (LRV / URV)" to "Measuring range (LRV / URV)", "4 mA değeri (LRV)" to "Value at 4 mA (LRV)",
    "20 mA değeri (URV)" to "Value at 20 mA (URV)", "Birim (m, bar, °C, m³/h…)" to "Unit (m, bar, °C, m³/h…)",
    "Karakteristik" to "Characteristic", "mA → değer" to "mA → value", "Ölçülen akım" to "Measured current",
    "Sinyal yüzdesi" to "Signal percent", "Durum (NAMUR NE 43)" to "Status (NAMUR NE 43)",
    "Normal ölçüm" to "Normal measurement", "Ölçüm aralığı altında (3,6–3,8 mA)" to "Below range (3.6–3.8 mA)",
    "Ölçüm aralığı üstünde (20,5–21 mA)" to "Above range (20.5–21 mA)",
    "Arıza: hat kopuk / sensör arızası (≤ 3,6 mA)" to "Failure: open loop / sensor fault (≤ 3.6 mA)",
    "Arıza: kısa devre / sensör arızası (≥ 21 mA)" to "Failure: short circuit / sensor fault (≥ 21 mA)",
    "Sinyal normal ölçüm aralığında değil: kabloyu, besleme gerilimini ve transmitteri kontrol et." to
        "Signal outside normal range: check wiring, supply voltage and transmitter.",
    "Değer → mA (simülasyon / kalibrasyon)" to "Value → mA (simulation / calibration)", "Proses değeri" to "Process value",
    "PLC ham değeri" to "PLC raw value", "Analog kart" to "Analog card", "Ham değer (raw)" to "Raw value",
    "Yarı skala (%50) ham değer" to "Half-scale (50 %) raw value", "Döngü yük direnci (loop load)" to "Loop load resistance",
    "Besleme gerilimi" to "Supply voltage", "Transmitter min. gerilimi" to "Transmitter min. voltage",
    "PLC giriş direnci + kablo + bariyer/izolatör direnci toplamı R_max'ı aşmamalı." to
        "PLC input + cable + barrier/isolator resistance must not exceed R_max.",
    // Çevirici
    "Güç: kW ↔ HP" to "Power: kW ↔ HP", "Metrik beygir (PS / BG)" to "Metric horsepower (PS)",
    "Kesit: AWG ↔ mm²" to "Cross-section: AWG ↔ mm²", "Çap" to "Diameter", "Karşılayan IEC kesit" to "Covering IEC size",
    "mm² → en yakın AWG" to "mm² → nearest AWG", "AWG kesiti" to "AWG area",
    "AWG kesitleri IEC kesitleriyle birebir eşleşmez; akım taşıma için daima eşit veya büyük IEC kesiti seç." to
        "AWG sizes do not match IEC sizes; always pick an equal or larger IEC size.",
    "Direnç renk kodu" to "Resistor colour code", "Bant sayısı" to "Number of bands", "1. rakam" to "1st digit",
    "2. rakam" to "2nd digit", "3. rakam" to "3rd digit", "Çarpan" to "Multiplier", "Tolerans" to "Tolerance",
    "Değer → renk (4 bant)" to "Value → colours (4 band)", "Sıcaklık ve basınç" to "Temperature and pressure",
    "Siyah" to "Black", "Kahverengi" to "Brown", "Kırmızı" to "Red", "Turuncu" to "Orange", "Sarı" to "Yellow",
    "Yeşil" to "Green", "Mavi" to "Blue", "Mor" to "Violet", "Gri" to "Grey", "Beyaz" to "White",
    "Altın" to "Gold", "Gümüş" to "Silver",
    // Başvuru / veri
    "IP kodu çöz (ör. IP65, IPX5)" to "Decode IP code (e.g. IP65, IPX5)",
    "Kod veya kelime (ör. 2330, toprak, fan)" to "Code or word (e.g. 2330, earth, fan)",
    "Sonuç yok. Listede olmayan kodu uydurma yerine kılavuzdan kontrol et." to "No result. Check the drive manual for codes not listed.",
    "Adımlar için dokun" to "Tap for steps",
    // Geçmiş
    " Tümünü PDF paylaş" to " Share all as PDF", "Temizle" to "Clear",
    "Henüz kayıt yok. Bir hesap sonucundaki kaydet simgesine dokunarak buraya ekleyebilirsin." to
        "No entries yet. Tap the save icon on any result to add it here.",
    // Ayarlar
    "Tema" to "Theme", "Sistem" to "System", "Açık" to "Light", "Koyu" to "Dark", "Dil" to "Language",
    "Hakkında" to "About",
    "Sorumluluk reddi" to "Disclaimer", "Anladım" to "I understand",
    DISCLAIMER to "This app is for pre-sizing and quick field reference. Results do not replace design approval, " +
        "measurement, manufacturer data or a qualified engineer's decision. Tables and fault codes are given with their " +
        "sources; check the original standard and manual for critical work. Electrical work must only be done by " +
        "qualified persons with the supply isolated and safety measures in place.",
)
