package com.aleksekhhin.lovence.domain.adapty

import com.adapty.models.AdaptyFlow
import java.util.Locale

/** A flat key, e.g. `onboardingType`. */
fun AdaptyFlow.remoteValue(key: String): String? = pickConfig()?.dataMap?.get(key)?.toString()

/** The raw JSON of the same config, for the keys that are nested rather than flat. */
fun AdaptyFlow.remoteJson(): String? = pickConfig()?.jsonString

/** Device language, then English, then whatever there is. */
private fun AdaptyFlow.pickConfig() = remoteConfigs
    .filter { it.jsonString.isNotBlank() && it.jsonString != "{}" }
    .let { configs ->
        val lang = Locale.getDefault().language
        configs.firstOrNull { it.locale.startsWith(lang) }
            ?: configs.firstOrNull { it.locale.startsWith("en") }
            ?: configs.firstOrNull()
    }
