package com.aleksekhhin.lovence.domain.safety

import androidx.annotation.StringRes
import com.aleksekhhin.lovence.R
import java.util.Locale

/**
 * Free, confidential lines per country (ported from iOS `RDSafetyLines`, 2026-10-05). Only countries with
 * well-established lines are listed; anywhere else the screen points to the worldwide directory and the
 * local emergency number. Numbers must be verified with the team before release and kept current.
 */
/** [detailRes] rather than a literal: the number is the same everywhere, the words around it are not. */
data class SafetyLine(val id: String, val name: String, @StringRes val detailRes: Int, val isText: Boolean, val uri: String, val primary: Boolean = false)
data class SafetyCountry(val code: String, val emergencyNumber: String, val lines: List<SafetyLine>) {
    val name: String get() = Locale("", code).getDisplayCountry(Locale.getDefault()).ifBlank { code }

    /** The line to surface when someone describes abuse: a domestic-abuse line where the country has one. */
    val abuseLine: SafetyLine?
        get() = lines.firstOrNull { it.id.endsWith("_dv") || it.id.contains("respect") }
            ?: lines.firstOrNull { it.primary } ?: lines.firstOrNull()
}

object SafetyLines {
    const val DIRECTORY_URL = "https://findahelpline.com"
    const val THERAPIST_URL = "https://www.psychologytoday.com"

    fun forDevice(): SafetyCountry? = byCode(Locale.getDefault().country)
    fun byCode(code: String?) = all.firstOrNull { it.code.equals(code, ignoreCase = true) }

    val all = listOf(
        SafetyCountry("US", "911", listOf(
            SafetyLine("us_988", "988 Suicide & Crisis Lifeline", R.string.safety_detail_us_988, false, "tel:988", primary = true),
            SafetyLine("us_ctl", "Crisis Text Line", R.string.safety_detail_us_ctl, true, "sms:741741?body=HOME"),
            SafetyLine("us_dv", "National Domestic Violence Hotline", R.string.safety_detail_us_dv, false, "tel:18007997233"),
        )),
        SafetyCountry("CA", "911", listOf(SafetyLine("ca_988", "9-8-8 Suicide Crisis Helpline", R.string.safety_detail_ca_988, false, "tel:988", primary = true))),
        SafetyCountry("GB", "999", listOf(
            SafetyLine("gb_samaritans", "Samaritans", R.string.safety_detail_gb_samaritans, false, "tel:116123", primary = true),
            SafetyLine("gb_shout", "Shout", R.string.safety_detail_gb_shout, true, "sms:85258?body=SHOUT"),
            SafetyLine("gb_dv", "National Domestic Abuse Helpline", R.string.safety_detail_gb_dv, false, "tel:08082000247"),
        )),
        SafetyCountry("IE", "112", listOf(
            SafetyLine("ie_samaritans", "Samaritans", R.string.safety_detail_ie_samaritans, false, "tel:116123", primary = true),
            SafetyLine("ie_text", "Text About It", R.string.safety_detail_ie_text, true, "sms:50808?body=HELLO"),
        )),
        SafetyCountry("AU", "000", listOf(
            SafetyLine("au_lifeline", "Lifeline", R.string.safety_detail_au_lifeline, false, "tel:131114", primary = true),
            SafetyLine("au_respect", "1800RESPECT", R.string.safety_detail_au_respect, false, "tel:1800737732"),
        )),
        SafetyCountry("NZ", "111", listOf(SafetyLine("nz_1737", "Need to talk?", R.string.safety_detail_nz_1737, false, "tel:1737", primary = true))),
        SafetyCountry("DE", "112", listOf(SafetyLine("de_telefonseelsorge", "TelefonSeelsorge", R.string.safety_detail_de_telefonseelsorge, false, "tel:08001110111", primary = true))),
    )
}
