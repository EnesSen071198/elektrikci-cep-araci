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
