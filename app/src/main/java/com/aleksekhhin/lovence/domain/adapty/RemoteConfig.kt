package com.aleksekhhin.lovence.domain.adapty

import com.adapty.models.AdaptyFlow
import java.util.Locale

/** Remote config is per locale; keys live in English. User's language → en → first non-empty (team doc §4). */
fun AdaptyFlow.remoteValue(key: String): String? {
    val configs = remoteConfigs.filter { it.jsonString.isNotBlank() && it.jsonString != "{}" }
    val lang = Locale.getDefault().language
    val cfg = configs.firstOrNull { it.locale.startsWith(lang) } ?: configs.firstOrNull { it.locale.startsWith("en") } ?: configs.firstOrNull()
    return cfg?.dataMap?.get(key)?.toString()
}
