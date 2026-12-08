package com.aleksekhhin.lovence.domain.webfunnel

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLDecoder

/**
 * The identity a FunnelFox link carries, ported from iOS `WebFunnelPayload`. Two shapes, same as
 * there:
 *  - `deep_link_value` holding a JSON `{"user_id": …, "email": …}` (priority);
 *  - the flat link parameters `ffkey` + `email`, FunnelFox's own template.
 *
 * A flat `user_id` outside the JSON is deliberately not trusted — any attribution link can carry
 * one. Pure and Android-free so it is unit-testable; the repository does the side effects.
 */
data class WebFunnelPayload(val userId: String, val email: String?) {
    companion object {
        /** `null` when the parameters carry no usable identity. */
        fun from(parameters: Map<String, Any?>): WebFunnelPayload? =
            fromDeepLinkValue(parameters[KEY_DEEP_LINK_VALUE]?.let(::asString))
                ?: of(asString(parameters[KEY_FFKEY]), asString(parameters[KEY_EMAIL]))

        /** Same as [from], for the raw `deep_link_value` string alone (the UDL path). */
        fun fromDeepLinkValue(raw: String?): WebFunnelPayload? {
            if (raw.isNullOrEmpty()) return null
            // The value arrives percent-encoded from a click and already decoded from conversion data.
            for (candidate in listOfNotNull(raw, decodeOrNull(raw))) {
                val root = parseObject(candidate) ?: continue
                val userId = root[KEY_USER_ID]?.let { runCatching { it.jsonPrimitive.content }.getOrNull() }
                of(userId, root[KEY_EMAIL]?.let { runCatching { it.jsonPrimitive.content }.getOrNull() })
                    ?.let { return it }
            }
            return null
        }

        /**
         * `true` for a click through the web funnel's OneLink — `pid` / `media_source` / `af_pid`
         * is `fnlfx`, or there is an `ffkey` even left unfilled. Such a link is the web2app
         * hand-off, not a campaign deeplink, whether or not it carried a usable identity.
         *
         * `af_pid` is in the list on the strength of the team's Web2App doc, which names these
         * three keys as the single place an error silently breaks FunnelFox; iOS checks only the
         * first two.
         */
        fun isWebFunnelClick(parameters: Map<String, Any?>): Boolean {
            if (parameters[KEY_FFKEY] != null) return true
            return MEDIA_SOURCE_KEYS.any { asString(parameters[it])?.lowercase() == MEDIA_SOURCE }
        }

        /**
         * The campaign fields the OneLink carries, for the analytics properties of a web2app
         * buyer (LOVAN-24). Keys are taken as the funnel writes them, plus the names AppsFlyer
         * substitutes its own values under, so the same call works for a click payload and for
         * conversion data. Absent and placeholder values are dropped rather than reported.
         */
        fun campaign(parameters: Map<String, Any?>): Map<String, String> =
            CAMPAIGN_KEYS.mapNotNull { (property, keys) ->
                keys.firstNotNullOfOrNull { key -> clean(asString(parameters[key])) }?.let { property to it }
            }.toMap()

        /**
         * The same data without the parameters that say who the buyer is — what attribution
         * (Skarb, Adapty) gets. A web2app OneLink carries the buyer's email and ids; attribution
         * needs none of them. Same four keys AI Baby Android strips.
         */
        fun <V> withoutIdentity(data: Map<String, V>): Map<String, V> = data.filterKeys { it !in IDENTITY_KEYS }

        private fun of(userId: String?, email: String?): WebFunnelPayload? {
            val id = validUserId(userId) ?: return null
            return WebFunnelPayload(id, validEmail(email))
        }

        /**
         * Drops empty values and template placeholders the funnel failed to fill in
         * (`{{user.id}}`, `{{email}}`), and decodes percent-escapes (`%40` in an email).
         */
        private fun clean(value: String?): String? {
            val raw = value?.trim() ?: return null
            val decoded = decodeOrNull(raw) ?: raw
            if (decoded.isEmpty() || decoded.equals("null", ignoreCase = true)) return null
            if (decoded.contains('{') || decoded.contains('}')) return null
            return decoded
        }

        /**
         * Rejects ids with whitespace or longer than [MAX_USER_ID_LENGTH] on top of [clean] — an
         * unfilled placeholder would otherwise collapse every buyer into one shared profile.
         */
        private fun validUserId(value: String?): String? =
            clean(value)?.takeIf { it.none(Char::isWhitespace) && it.length <= MAX_USER_ID_LENGTH }

        /** An email without `@` is junk (`null`, a stray value), not an address. */
        private fun validEmail(value: String?): String? = clean(value)?.takeIf { it.contains('@') }

        private fun parseObject(raw: String): JsonObject? =
            runCatching { JSON.parseToJsonElement(raw).jsonObject }.getOrNull()

        /**
         * Percent-escapes only. `URLDecoder` also turns `+` into a space, which is right for a
         * form field and wrong here: a literal plus is valid in an email (`name+tag@…`), and the
         * link never encodes a space that way.
         */
        private fun decodeOrNull(raw: String): String? =
            runCatching { URLDecoder.decode(raw.replace("+", "%2B"), "UTF-8") }.getOrNull()

        /** `user_id` may arrive as a string or a number depending on how the link was built. */
        private fun asString(value: Any?): String? = when (value) {
            is String -> value
            is Number -> if (value.toDouble() == value.toLong().toDouble()) value.toLong().toString() else value.toString()
            else -> null
        }

        private val JSON = Json { ignoreUnknownKeys = true; isLenient = true }
        private const val KEY_DEEP_LINK_VALUE = "deep_link_value"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"

        private val IDENTITY_KEYS = setOf(KEY_DEEP_LINK_VALUE, KEY_FFKEY, KEY_USER_ID, KEY_EMAIL)

        /** Flat parameter carrying the FunnelFox user id. */
        private const val KEY_FFKEY = "ffkey"

        /** AppsFlyer media source of the web funnel's OneLink (`pid=fnlfx`). */
        private const val MEDIA_SOURCE = "fnlfx"

        /** Where the media source sits: `pid` on a click, `media_source` in conversion data. */
        private val MEDIA_SOURCE_KEYS = listOf("pid", "media_source", "af_pid")
        private const val MAX_USER_ID_LENGTH = 128

        /**
         * Analytics property name → the link parameters it can arrive in, most specific first.
         * The first list is the funnel's own (`campaign_id={{campaign.id}}` and friends, as the
         * live Lovence funnel writes them); the second is AppsFlyer's equivalent, which is what
         * conversion data comes back with.
         */
        private val CAMPAIGN_KEYS = listOf(
            "campaign_id" to listOf("campaign_id", "af_c_id"),
            "adset_id" to listOf("adset_id", "af_adset_id"),
            "utm_campaign" to listOf("utm_campaign", "c", "campaign"),
            "adset" to listOf("no_adset", "af_adset", "adset"),
            "ad" to listOf("original_url_ad", "af_ad", "ad"),
        )
    }
}
