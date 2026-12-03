package io.github.enessen.cepelektrik.core.data

/** Kısa başvuru tabloları (IP, IK, iletken ve buton renkleri). */
object ReferenceTables {

    data class Row(val key: String, val text: String)
    data class Table(val title: String, val source: String, val rows: List<Row>)

    val IP_FIRST = Table(
        "IP 1. rakam: katı cisim / toz", "IEC 60529",
        listOf(
            Row("0", "Koruma yok"),
            Row("1", "> 50 mm cisimler (el sırtı)"),
            Row("2", "> 12,5 mm cisimler (parmak)"),
            Row("3", "> 2,5 mm cisimler (alet)"),
            Row("4", "> 1,0 mm cisimler (tel)"),
            Row("5", "Toza karşı korumalı (sınırlı giriş, zararsız)"),
            Row("6", "Toz geçirmez"),
        ),
    )

    val IP_SECOND = Table(
        "IP 2. rakam: su", "IEC 60529",
        listOf(
            Row("0", "Koruma yok"),
            Row("1", "Dikey damlayan su"),
            Row("2", "15°'ye kadar eğikken damlayan su"),
            Row("3", "Püskürtülen su (60°'ye kadar)"),
            Row("4", "Her yönden sıçrayan su"),
            Row("5", "Su jeti"),
            Row("6", "Güçlü su jeti"),
            Row("7", "Geçici daldırma (1 m'ye kadar)"),
            Row("8", "Sürekli daldırma (üretici koşulları)"),
            Row("9", "Yüksek basınçlı, yüksek sıcaklıkta su jeti (IPX9)"),
        ),
    )

    val IK = Table(
        "IK darbe dayanımı", "IEC 62262",
        listOf(
            Row("IK00", "Koruma yok"),
            Row("IK01", "0,14 J"), Row("IK02", "0,2 J"), Row("IK03", "0,35 J"), Row("IK04", "0,5 J"),
            Row("IK05", "0,7 J"), Row("IK06", "1 J"), Row("IK07", "2 J"), Row("IK08", "5 J"),
            Row("IK09", "10 J"), Row("IK10", "20 J"),
        ),
    )

    val CONDUCTOR_COLORS = Table(
        "AG iletken renkleri (AC)", "IEC 60445 / HD 308 S2",
        listOf(
            Row("L1", "Kahverengi"),
            Row("L2", "Siyah"),
            Row("L3", "Gri"),
            Row("N", "Mavi"),
            Row("PE", "Yeşil-sarı"),
            Row("PEN", "Yeşil-sarı + uçlarda mavi işaret (veya mavi + yeşil-sarı işaret)"),
        ),
    )

    val MACHINE_WIRING = Table(
        "Makine panosu iç kablolama (önerilen)", "IEC 60204-1 madde 13.2.4",
        listOf(
            Row("Siyah", "AC ve DC güç devreleri"),
            Row("Kırmızı", "AC kumanda devreleri"),
            Row("Mavi", "DC kumanda devreleri"),
            Row("Turuncu", "Ana şalter kapalıyken enerjili kalan kilitleme (interlock) devreleri"),
        ),
    )

    val PUSHBUTTON_COLORS = Table(
        "Buton renkleri", "IEC 60204-1 madde 10.2.1 / IEC 60073",
        listOf(
            Row("Kırmızı", "Acil durdurma, durdur / kapat"),
            Row("Sarı", "Anormal durum, müdahale"),
            Row("Yeşil", "Başlat / aç (normal)"),
            Row("Mavi", "Zorunlu eylem (ör. reset)"),
            Row("Beyaz / gri / siyah", "Atanmış özel anlamı olmayan genel işlevler"),
        ),
    )

    val INDICATOR_COLORS = Table(
        "Sinyal lambası renkleri", "IEC 60204-1 madde 10.3.2",
        listOf(
            Row("Kırmızı", "Acil: tehlikeli durum, hemen müdahale"),
            Row("Sarı", "Anormal: kritik duruma yaklaşma"),
            Row("Mavi", "Zorunlu: operatör eylemi gerekli"),
            Row("Yeşil", "Normal çalışma"),
            Row("Beyaz", "Nötr: diğer durumlar"),
        ),
    )

    val ALL = listOf(IP_FIRST, IP_SECOND, IK, CONDUCTOR_COLORS, MACHINE_WIRING, PUSHBUTTON_COLORS, INDICATOR_COLORS)

    /** "IP54" gibi bir kodu açıklar. X rakamı "belirtilmemiş" demektir. */
    fun explainIp(code: String): List<String> {
        val m = Regex("""^IP([0-6X])([0-9X])(K?)$""").matchEntire(code.trim().uppercase().replace(" ", ""))
            ?: throw IllegalArgumentException("Geçerli bir IP kodu gir (ör. IP54, IP65, IPX5)")
        val (a, b, _) = m.destructured
        val first = if (a == "X") "Katı cisim: belirtilmemiş" else "Katı cisim: " + IP_FIRST.rows.first { it.key == a }.text
        val second = if (b == "X") "Su: belirtilmemiş" else "Su: " + IP_SECOND.rows.first { it.key == b }.text
        return listOf(first, second)
    }
}
