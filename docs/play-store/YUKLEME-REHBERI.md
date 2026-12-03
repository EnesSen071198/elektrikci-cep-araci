# Play Store Yükleme Rehberi: Elektrikçi Cep

Kontrol tarihi: 3 Aralık 2026. Play kuralları değişebiliyor; konsol farklı bir şey isterse konsoldaki geçerlidir.

## 0. Özet: kim ne yapar

| İş | Kim | Nerede |
|---|---|---|
| Mağaza metni, ikon, öne çıkan görsel, gizlilik politikası metni | Hazır | `docs/play-store/`, `docs/privacy-policy.md` |
| İmzalı AAB | GitHub Actions (anahtarı sen ürettirirsin) | Actions → Release (Play) |
| Geliştirici hesabı, kimlik doğrulama | Sen | play.google.com/console |
| Telefon ekran görüntüleri | Hazır (CI) | `docs/screenshots/` |
| Gizlilik politikasını herkese açık URL'ye koymak | Sen | gist.github.com |
| 12 test kullanıcısı × 14 gün kapalı test | Sen | Play Console → Test |

## 1. Hazır bilgiler ve dosyalar

| Alan | Değer / Dosya | Sınır |
|---|---|---|
| Paket adı (applicationId) | `io.github.enessen071198.elektrikcicep` | Yüklemeden sonra **değişmez** |
| Uygulama adı | `Elektrikçi Cep: Saha Hesapları` | ≤ 30 karakter (tam 30) |
| Kısa açıklama | `listing-tr.md` | ≤ 80 karakter (75) |
| Tam açıklama | `listing-tr.md` | ≤ 4000 karakter (~1235) |
| Uygulama ikonu | `gorseller/ikon-512.png` | 512×512 PNG, ≤ 1 MB |
| Öne çıkan görsel | `gorseller/one-cikan-1024x500.png` | 1024×500 PNG/JPG, saydamlık yok |
| Telefon ekran görüntüleri | Hazır: `docs/screenshots/` (8 adet, 1200×2400, CI'da otomatik üretilir) | En az 2, en fazla 8; kenar 320–3840 px |
| Kategori | Uygulama → Araçlar (Tools) | |
| İletişim e-postası | **Senden** (mağazada herkese görünür) | Zorunlu |
| Gizlilik politikası URL'si | **Senden**: bkz. Adım 3 | Zorunlu |
| Fiyat | Ücretsiz | Ücretsizden ücretliye sonradan geçilemez |
| Varsayılan dil | Türkçe (tr-TR) | |

> İpucu: Ekran görüntüleri için telefonda Ayarlar → Karanlık tema kapalı, dil Türkçe olsun. Örnek değerlerle hesap yapıp sonucu ekranda bırak (ör. 15 kW motor, 50 m kablo).

## 2. Geliştirici hesabı (bir kez)

1. play.google.com/console → Google hesabınla gir → **Kişisel** hesap türünü seç (kuruluş hesabı D-U-N-S numarası ister, gerek yok).
2. 25 USD bir kerelik kayıt ücretini öde.
3. Kimlik doğrulaması: kimlik belgesi + adres + telefon. Onay birkaç gün sürebilir.
4. Konsol isterse Play Console mobil uygulamasıyla gerçek bir Android cihazı doğrula.
5. Konsolda "Android geliştirici doğrulaması / paket adını kaydet" adımı çıkarsa paket adını gir: `io.github.enessen071198.elektrikcicep`.

## 3. Gizlilik politikasını yayınla (5 dk)

Repo private olduğu için GitHub'daki dosyanın linki çalışmaz.

1. gist.github.com → `docs/privacy-policy.md` içeriğini yapıştır → dosya adı `gizlilik-politikasi.md`.
2. **Create public gist** → çıkan adresi kopyala. Bu adres "Gizlilik politikası URL'si" olur.

## 4. İmzalı AAB üret (JDK kurmana gerek yok)

1. GitHub → repo → **Settings → Secrets and variables → Actions → New repository secret**
   - `KEYSTORE_PASSWORD`: en az 8 karakterlik güçlü bir parola. Parola yöneticine de kaydet.
2. **Actions → "Yükleme anahtarı + ilk AAB (bir kez)" → Run workflow** (ilk imzalı AAB de bu çalışmada çıkar) → sertifika adına adını yaz → çalıştır.
3. Bitince çalışmanın altındaki **upload-anahtari** artifact'ini indir (7 gün sonra silinir). İçinde:
   - `upload.jks`: **anahtarın kendisi**. Google Drive + USB gibi 2 ayrı yere yedekle.
   - `upload.jks.b64.txt`: içindeki tek satırı kopyala → yeni secret `KEYSTORE_BASE64` olarak ekle.
4. **Actions → Release (Play) → Run workflow** → bitince **elektrikci-cep-release** artifact'inde `elektrikci-cep.aab` var. Play'e yüklenecek dosya bu.
   - Alternatif: bana "v1.0.0 etiketini at" de; aynı AAB GitHub Releases'a da konur.

⚠️ `upload.jks` ya da parolası kaybolursa uygulama silinmez. Play App Signing açık olduğu için Google destekten **yükleme anahtarı sıfırlama** istenir, ama birkaç gün sürer. Yedek almayı atlama.

## 5. Uygulamayı oluştur

1. Play Console → **Uygulama oluştur** → ad, varsayılan dil Türkçe, "Uygulama", "Ücretsiz" → beyanları onayla.
2. Sol menü **Panel (Dashboard)** adımları sırayla yönlendirir; aşağıdaki formlar onun içindedir.

## 6. Uygulama içeriği (App content) formları: hazır cevaplar

| Form | Cevap |
|---|---|
| Gizlilik politikası | Adım 3'teki gist URL'si |
| Uygulama erişimi | Tüm işlevler özel erişim gerektirmeden kullanılabilir |
| Reklamlar | Hayır, reklam içermiyor |
| Reklam kimliği (Advertising ID) | Hayır, kullanılmıyor |
| İçerik derecelendirmesi (IARC) | Kategori: "Yardımcı program, Verimlilik, İletişim veya Diğer"; şiddet/cinsellik/kumar/kullanıcı etkileşimi sorularının hepsi **Hayır** → 3+ beklenir |
| Hedef kitle ve içerik | Yaş grubu: **18 ve üzeri**; çocuklara yönelik değil |
| Veri güvenliği (Data safety) | "Kullanıcı verisi topluyor veya paylaşıyor mu?" → **Hayır**. İnternet izni yok, analiz/reklam SDK'sı yok. Geçmiş ve favoriler yalnızca cihazda; PDF paylaşımı kullanıcının başlattığı Android paylaşım menüsüdür. |
| Haber uygulaması | Hayır |
| Devlet uygulaması | Hayır |
| Finansal özellikler | Hiçbiri |
| Sağlık uygulaması | Hayır |

## 7. Mağaza girişi (Main store listing)

1. **Büyüme → Mağaza varlığı → Ana mağaza girişi**: ad, kısa ve tam açıklama (`listing-tr.md`'den kopyala).
2. İkon ve öne çıkan görseli `gorseller/` klasöründen yükle.
3. Telefon ekran görüntülerini yükle. Tablet görüntüleri isteğe bağlı.
4. **Mağaza ayarları**: kategori Araçlar, iletişim e-postası.
5. (İsteğe bağlı) İngilizce giriş ekle: arayüzün İngilizce dili var, ama ABB/SAP verisi Türkçe; açıklamada bunu belirt.

## 8. Test ve yayın

Yeni kişisel hesaplarda **üretime (production) doğrudan çıkılamaz**: en az **12 test kullanıcısı**, **kesintisiz 14 gün** kapalı teste katılmış olmalı. Ayrılıp geri giren ya da 14 günü doldurmayan sayılmaz.

1. **Dahili test (Internal testing)**: önce kendine. AAB'yi yükle, kendi e-postanı ekle, linkten Play'den kur, çalıştığını gör. İnceleme beklemez.
2. **Kapalı test (Closed testing)**: yeni sürüm oluştur → aynı AAB'yi yükle → sürüm notu yaz → test kullanıcılarını ekle (e-posta listesi ya da bir Google Grubu).
3. Katılım linkini **en az 12, tercihen 15–20** kişiye gönder. Fabrikadaki teknisyenler ve mühendisler ideal; hem gerçek geri bildirim olur hem başvuruda "test sırasında ne öğrendin" sorusuna somut cevap verirsin.
4. 14 gün dolunca **Panel → Üretime erişim başvurusu (Apply for production)**. Sorular: test sürecini, aldığın geri bildirimi, uygulamanın kime hitap ettiğini anlat. İnceleme genellikle 7 gün veya daha kısa.
5. Onaydan sonra **Üretim → Yeni sürüm** → AAB → ülkeler (Türkiye + istediğin diğerleri) → incelemeye gönder.

> İpucu: Kapalı test sırasında güncelleme yayınlamak test süresini bozmaz; geri bildirime göre düzeltme yapıp yeni AAB yükleyebilirsin. Her yeni AAB'nin sürüm kodu Release workflow'unun çalışma numarasından gelir, elle artırman gerekmez.

⚠️ Sık hata: AAB'yi `debug` APK ile karıştırmak. Play yalnızca **imzalı .aab** kabul eder; `elektrikci-cep-debug.apk` sadece telefonuna kurmak içindir.

## 9. Kaynaklar

- Yeni kişisel hesaplar için test şartı: https://support.google.com/googleplay/android-developer/answer/14151465
- Hedef API seviyesi (yeni uygulamalar API 36+; bizim targetSdk 36): https://support.google.com/googleplay/android-developer/answer/11926878
- Play Console gereksinimleri: https://support.google.com/googleplay/android-developer/answer/10788890
