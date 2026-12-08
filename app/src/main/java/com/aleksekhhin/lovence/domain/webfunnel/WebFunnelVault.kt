package com.aleksekhhin.lovence.domain.webfunnel

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * A second copy of the web2app identity that outlives the app's own data, so a buyer who
 * reinstalls is still a buyer. There is no email sign-in to fall back on — Android cannot check
 * a web purchase — so without this the only way back in is finding the link again.
 *
 * It mirrors the preferences and nothing more: whatever identity is stored there is stored here,
 * and Delete Account empties both.
 */
interface WebFunnelVault {
    /**
     * The identity a previous install left behind. `null` when there is none, when this install
     * has already asked, or when the store is unavailable — the caller cannot tell these apart
     * and does not need to.
     */
    suspend fun readOnceAfterInstall(): WebFunnelPayload?
    suspend fun save(identity: WebFunnelPayload)
    suspend fun clear()
}

/** The stored form: the same `{"user_id", "email"}` JSON the link itself carries, read by the same parser. */
object WebFunnelVaultCodec {
    fun encode(identity: WebFunnelPayload): ByteArray = buildJsonObject {
        put("user_id", identity.userId)
        identity.email?.let { put("email", it) }
    }.toString().toByteArray(Charsets.UTF_8)

    fun decode(bytes: ByteArray?): WebFunnelPayload? =
        bytes?.takeIf { it.isNotEmpty() }?.let { WebFunnelPayload.fromDeepLinkValue(String(it, Charsets.UTF_8)) }
}
