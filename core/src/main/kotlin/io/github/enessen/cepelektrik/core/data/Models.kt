package io.github.enessen.cepelektrik.core.data

import kotlinx.serialization.Serializable

@Serializable
data class FaultCodeBook(
    val sources: List<String>,
    val entries: List<FaultCode>,
)

/**
 * ABB sürücü arıza/uyarı kaydı.
 * [verified] = true yalnızca giriş, [source] alanında belirtilen ABB kılavuz sayfasıyla birebir kontrol edildiyse.
 */
@Serializable
data class FaultCode(
    val drive: String,
    val code: String,
    val type: String,
    val name: String,
    val nameTr: String,
    val cause: String,
    val action: String,
    val source: String,
    val verified: Boolean,
)

@Serializable
data class SapCheatSheet(
    val note: String,
    val transactions: List<SapTransaction>,
)

@Serializable
data class SapTransaction(
    val code: String,
    val title: String,
    val titleEn: String,
    val whenToUse: String,
    val steps: List<String>,
    val tips: List<String> = emptyList(),
    val pitfalls: List<String> = emptyList(),
    val related: List<String> = emptyList(),
)

/** Motor arıza teşhisi: belirti → olası neden → sahada kontrol. */
@Serializable
data class TroubleGuide(
    val note: String,
    val sources: List<String>,
    val symptoms: List<Symptom>,
)

@Serializable
data class Symptom(
    val id: String,
    val title: String,
    val titleEn: String,
    val causes: List<Cause>,
)

/** [source] standart/kılavuz adıdır; "Saha pratiği" yazanlar bir standarda dayanmaz. */
@Serializable
data class Cause(
    val cause: String,
    val checks: List<String>,
    val fix: String,
    val source: String,
)

/** İşaretlenebilir kontrol listeleri (LOTO, pano bakımı vb.). */
@Serializable
data class ChecklistBook(val lists: List<Checklist>)

@Serializable
data class Checklist(
    val id: String,
    val title: String,
    val titleEn: String,
    val source: String,
    val note: String = "",
    val items: List<String>,
)

/** ABB ACS580 / ACS880 devreye alma parametre rehberi. */
@Serializable
data class ParamGuide(
    val note: String,
    val sources: List<String>,
    val verified: Boolean,
    val steps: List<ParamStep>,
)

@Serializable
data class ParamStep(val title: String, val params: List<DriveParam>)

/** [drives]: parametrenin hangi sürücüde aynı numarayla bulunduğu ("ACS580", "ACS880"). */
@Serializable
data class DriveParam(
    val id: String,
    val name: String,
    val nameTr: String,
    val hint: String,
    val drives: List<String>,
)

/** Anahtar–açıklama satırlarından oluşan kopya kâğıtları (PLC, haberleşme). */
@Serializable
data class CheatBook(val sheets: List<CheatSheet>)

@Serializable
data class CheatSheet(
    val title: String,
    val source: String,
    val rows: List<CheatRow>,
    val pitfalls: List<String> = emptyList(),
)

@Serializable
data class CheatRow(val key: String, val text: String)
