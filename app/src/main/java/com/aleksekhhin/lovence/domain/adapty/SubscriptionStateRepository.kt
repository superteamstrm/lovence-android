package com.aleksekhhin.lovence.domain.adapty

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** The honest Adapty answer, and nothing else: analytics and the Profile row must not be fooled. */
data class SubscriptionState(val isSubscribed: Boolean = false, val isKnown: Boolean = false)

/**
 * `general.config` — a placement that is never rendered, read only for this. Adapty serves a
 * different remote config per audience, which is how a Play reviewer is recognised.
 *
 * Both default to false, and that is the safe direction for both: a malformed config or a dead
 * network must not hand the app out for free, nor advertise a web subscription that does not
 * exist yet.
 */
data class GeneralConfig(
    /** The review audience's pass: no paywall anywhere, no matter what Adapty says about the profile. */
    val freeAccess: Boolean = false,
    /** Whether web plans exist at all. While false the app shows no sign-in and no mention of them. */
    val webSubscription: Boolean = false,
    /** web2app (`ff_config`) — everything a FunnelFox buyer's Settings rows need. */
    val ff: FfConfig = FfConfig(),
)

/**
 * `ff_config` from the same remote config, keys matching iOS `GeneralConfig.FFConfig` so the two
 * dashboards stay one shape. Only a web user ever reads any of it.
 *
 * The two `show*` flags default to **true**, unlike `free_access` and `web_subscription` above.
 * They are not the barrier: a blank [cancelLink] or [supportEmail] already hides its own row, so
 * the safe-off direction is covered by the value itself, and the flag is only there to hide a row
 * whose value *is* configured. Defaulting it false would hide a working row every time the config
 * omits the key — which is how iOS resolves it too.
 */
data class FfConfig(
    /** FunnelFox cancellation funnel opened by Manage Subscription (`fpid` is appended). Blank hides the row. */
    val cancelLink: String = "",
    /** Support address for web buyers. Blank falls back to the app's own [com.aleksekhhin.lovence.domain.links.Links.SUPPORT_EMAIL]. */
    val supportEmail: String = "",
    val showSupport: Boolean = true,
    val showManageSubscription: Boolean = true,
    /** Name of the Adapty custom attribute holding the FunnelFox profile id, when it is not the usual one. */
    val fpidAttribute: String = "",
)

/** Single source of truth for "is this user on Plus". Fed by the profile listener and one getProfile at boot. */
interface SubscriptionStateRepository {
    val state: StateFlow<SubscriptionState>
    val config: StateFlow<GeneralConfig>
    fun start()

    /**
     * Re-reads `general.config` and with it the review audience's `free_access`. Revalidated, so
     * the pass cannot be served from a stale cache nor linger after the device leaves the
     * audience. Best effort: a failed read leaves the previous value alone, so a network blip can
     * neither hand out free access nor take it away mid-review.
     */
    suspend fun refreshAccessConfig()
}

class SubscriptionStateRepositoryImpl(private val client: AdaptyClient, private val scope: CoroutineScope) : SubscriptionStateRepository {
    private val _state = MutableStateFlow(SubscriptionState())
    override val state = _state.asStateFlow()
    private val _config = MutableStateFlow(GeneralConfig())
    override val config = _config.asStateFlow()

    override fun start() {
        client.setOnProfileUpdated { p -> _state.update { it.copy(isSubscribed = p.isSubscribed(), isKnown = true) } }
        scope.launch { client.getProfile().onSuccess { p -> _state.update { it.copy(isSubscribed = p.isSubscribed(), isKnown = true) } } }
        scope.launch { refreshAccessConfig() }
    }

    override suspend fun refreshAccessConfig() {
        val json = client.getFlow(Placement.GeneralConfig, revalidate = true).getOrNull()?.remoteJson() ?: return
        _config.value = parseGeneralConfig(json)
    }
}

/**
 * Anything that is not an explicit true reads as false — a malformed config, a renamed key or a
 * typo in the dashboard must not change behaviour. `true` quoted as a string counts, because a
 * dashboard field can emit a boolean that way.
 */
internal fun parseGeneralConfig(json: String): GeneralConfig = runCatching {
    val root = Json.parseToJsonElement(json).jsonObject
    val ff = root["ff_config"] as? JsonObject
    GeneralConfig(
        freeAccess = root.flag("review", "free_access"),
        webSubscription = root.flag("settings", "web_subscription"),
        ff = FfConfig(
            cancelLink = ff.text("ff_cancel_link"),
            supportEmail = ff.text("ff_web_support"),
            showSupport = ff.flag("web_show_support", default = true),
            showManageSubscription = ff.flag("web_show_manage_sub", default = true),
            fpidAttribute = ff.text("ff_fpid_attribute"),
        ),
    )
}.getOrDefault(GeneralConfig())

private fun JsonObject.flag(block: String, key: String): Boolean =
    (this[block] as? JsonObject).flag(key, default = false)

private fun JsonObject?.flag(key: String, default: Boolean): Boolean {
    val value = this?.get(key)?.jsonPrimitive ?: return default
    return value.booleanOrNull ?: when {
        value.content.equals("true", ignoreCase = true) -> true
        value.content.equals("false", ignoreCase = true) -> false
        else -> default
    }
}

private fun JsonObject?.text(key: String): String =
    this?.get(key)?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
