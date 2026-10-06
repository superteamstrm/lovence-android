package com.aleksekhhin.lovence.domain.safety

import java.util.Locale

/**
 * Free, confidential lines per country (ported from iOS `RDSafetyLines`, 2026-10-05). Only countries with
 * well-established lines are listed; anywhere else the screen points to the worldwide directory and the
 * local emergency number. Numbers must be verified with the team before release and kept current.
 */
data class SafetyLine(val id: String, val name: String, val detail: String, val isText: Boolean, val uri: String, val primary: Boolean = false)
data class SafetyCountry(val code: String, val emergencyNumber: String, val lines: List<SafetyLine>) {
    val name: String get() = Locale("", code).getDisplayCountry(Locale.getDefault()).ifBlank { code }
}

object SafetyLines {
    const val DIRECTORY_URL = "https://findahelpline.com"
    const val THERAPIST_URL = "https://www.psychologytoday.com"

    fun forDevice(): SafetyCountry? = byCode(Locale.getDefault().country)
    fun byCode(code: String?) = all.firstOrNull { it.code.equals(code, ignoreCase = true) }

    val all = listOf(
        SafetyCountry("US", "911", listOf(
            SafetyLine("us_988", "988 Suicide & Crisis Lifeline", "Call or text 988 · 24/7 · English and Spanish", false, "tel:988", primary = true),
            SafetyLine("us_ctl", "Crisis Text Line", "Text HOME to 741741 · a trained counselor replies", true, "sms:741741?body=HOME"),
            SafetyLine("us_dv", "National Domestic Violence Hotline", "1-800-799-7233 · text START to 88788 · if you feel unsafe with them", false, "tel:18007997233"),
        )),
        SafetyCountry("CA", "911", listOf(SafetyLine("ca_988", "9-8-8 Suicide Crisis Helpline", "Call or text 988 · 24/7 · English and French", false, "tel:988", primary = true))),
        SafetyCountry("GB", "999", listOf(
            SafetyLine("gb_samaritans", "Samaritans", "Call 116 123 · free, 24/7", false, "tel:116123", primary = true),
            SafetyLine("gb_shout", "Shout", "Text SHOUT to 85258 · free, 24/7", true, "sms:85258?body=SHOUT"),
            SafetyLine("gb_dv", "National Domestic Abuse Helpline", "0808 2000 247 · free, 24/7", false, "tel:08082000247"),
        )),
        SafetyCountry("IE", "112", listOf(
            SafetyLine("ie_samaritans", "Samaritans", "Call 116 123 · free, 24/7", false, "tel:116123", primary = true),
            SafetyLine("ie_text", "Text About It", "Text HELLO to 50808 · free, 24/7", true, "sms:50808?body=HELLO"),
        )),
        SafetyCountry("AU", "000", listOf(
            SafetyLine("au_lifeline", "Lifeline", "Call 13 11 14 · 24/7", false, "tel:131114", primary = true),
            SafetyLine("au_respect", "1800RESPECT", "1800 737 732 · domestic, family and sexual violence", false, "tel:1800737732"),
        )),
        SafetyCountry("NZ", "111", listOf(SafetyLine("nz_1737", "Need to talk?", "Call or text 1737 · free, 24/7", false, "tel:1737", primary = true))),
        SafetyCountry("DE", "112", listOf(SafetyLine("de_telefonseelsorge", "TelefonSeelsorge", "0800 111 0 111 · free, 24/7", false, "tel:08001110111", primary = true))),
    )
}
