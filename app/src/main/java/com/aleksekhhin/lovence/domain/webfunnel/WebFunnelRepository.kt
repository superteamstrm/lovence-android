package com.aleksekhhin.lovence.domain.webfunnel

import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.adapty.AdaptyClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * web2app (FunnelFox): the buyer pays on the website, installs through an AppsFlyer OneLink
 * (`pid=fnlfx`) carrying the identity, and the app recognises them on first launch. Ported from
 * iOS `WebFunnelManager`, minus the pieces Lovence has no use for — there is no second provider to
 * route between and no app-group mirror to keep.
 *
 * **A web user is decided by the link, not by the plan.** The flag goes up as soon as a link with
 * a usable identity arrives, before Adapty has said anything, because that is what lets onboarding
 * and the paywalls be skipped on the very first frame. The plan itself follows separately:
 * `Adapty.identify` attaches this install to the web profile and `premium_web` then arrives
 * through the normal profile listener (`SubscriptionStateRepository`).
 */
interface WebFunnelRepository {
    /** `true` once a FunnelFox link with an identity has been seen on this install. */
    val isWebUser: StateFlow<Boolean>

    /** The stored FunnelFox user id, or `null` for an ordinary install. */
    val userId: String?

    /** Re-raises the stored identity at boot. Cheap and synchronous — no network. */
    fun start()

    /**
     * Ingests one AppsFlyer payload. Safe to call from both the conversion-data and the
     * resolved-deeplink callbacks: they can arrive in either order on a first launch, and a
     * repeated identity is recognised and not re-identified.
     */
    fun link(parameters: Map<String, Any?>, source: String)

    /**
     * Suspends until this launch has an answer about the link — a payload was ingested, or
     * AppsFlyer reported no deeplink. Returns at once on a later launch, where the stored flag
     * already answers the question. The splash uses it so onboarding never flashes before a
     * deferred deeplink lands.
     */
    suspend fun awaitFirstLink()

    /** Called from the AppsFlyer callbacks when there is no web funnel payload to ingest. */
    fun noLink()

    /**
     * The FunnelFox cancellation funnel for this buyer: [base] (`ff_cancel_link`) with `fpid`
     * appended. `null` for a non-web user or a missing/unusable link — the Manage Subscription row
     * is hidden in that case. `fpid` is the `fnlfx_profile_id` custom attribute of the Adapty
     * profile, falling back to the deeplink's own `user_id`.
     */
    suspend fun cancellationUrl(base: String?, attributeOverride: String?): String?

    /**
     * Delete Account: forgets the web2app identity and drops the flag. The app has no
     * registration, so this link is the only account there is to delete. The erased id is
     * remembered, because AppsFlyer replays the install's conversion data on every launch and
     * would otherwise link the same buyer straight back; a link they tap again still does.
     * Nothing is cancelled on the website — the plan itself lives there.
     */
    suspend fun unlink()

    companion object {
        /** [link] source of the install's conversion data — the only one a deletion is held against. */
        const val SOURCE_CONVERSION = "conversion"

        /** [link] source of an identity read back from [WebFunnelVault] after a reinstall. */
        const val SOURCE_RESTORED = "restored"
    }
}

/**
 * Whether this payload is only a stored copy repeating an identity the user deleted — the
 * install's conversion data, or a Block Store entry whose deletion did not go through. Anything
 * the person did themselves (a tap on the link) is not a replay.
 */
internal fun isReplayOfDeleted(source: String, userId: String, deletedUserId: String?): Boolean =
    userId == deletedUserId && (source == WebFunnelRepository.SOURCE_CONVERSION || source == WebFunnelRepository.SOURCE_RESTORED)

class WebFunnelRepositoryImpl(
    private val prefs: PreferencesRepository,
    private val adapty: AdaptyClient,
    private val analytics: AnalyticsRepository,
    private val scope: CoroutineScope,
    private val vault: WebFunnelVault,
) : WebFunnelRepository {
    private val _isWebUser = MutableStateFlow(false)
    override val isWebUser = _isWebUser.asStateFlow()
    override val userId: String? get() = prefs.webFunnelUserId()

    /** Completed by the first definitive answer of this launch, whichever callback brings it. */
    private val firstLink = CompletableDeferred<Unit>()

    /** One link at a time: the two callbacks must not interleave a write with an identify. */
    private val mutex = Mutex()

    /** Vault writes are serialised on their own lock so a link and a deletion racing each other leave it on the last word. */
    private val vaultMutex = Mutex()

    /** `Adapty.identify` runs once per launch per identity; a new link resets it. */
    private var identified: String? = null

    /**
     * Campaign fields from the link, for the analytics properties. Held only for this launch: the
     * identity is what has to survive, the campaign is reported once when it arrives. The two
     * AppsFlyer callbacks can carry different subsets, so a later empty one never erases an
     * earlier populated one.
     */
    private var campaign: Map<String, String> = emptyMap()

    override fun start() {
        val stored = prefs.webFunnelUserId()
        web2app("start: storedUserId=$stored")
        if (stored == null) {
            // A fresh install with no link yet: a previous install may have left the buyer's
            // identity in Block Store. Replayed as an ordinary link; a real one arriving
            // meanwhile is the newer truth and wins.
            scope.launch {
                val restored = vault.readOnceAfterInstall() ?: return@launch
                if (prefs.webFunnelUserId() == null) runLink(restored, source = WebFunnelRepository.SOURCE_RESTORED)
            }
            return
        }
        _isWebUser.value = true
        // A relaunch: the stored identity is re-attached so `premium_web` is read again.
        // Idempotent, and the profile listener carries the result as usual.
        scope.launch { runLink(WebFunnelPayload(stored, prefs.webFunnelEmail()), source = SOURCE_STORED) }
    }

    override fun link(parameters: Map<String, Any?>, source: String) {
        val payload = WebFunnelPayload.from(parameters)
        campaign = WebFunnelPayload.campaign(parameters).ifEmpty { campaign }
        web2app("link(source=$source): payload=$payload campaign=$campaign keys=${parameters.keys}")
        if (payload == null) {
            // An attributed FunnelFox click with no usable identity still means "web funnel", but
            // there is nothing to identify with, so it cannot unlock anything. Let the splash go.
            noLink()
            return
        }
        scope.launch { runLink(payload, source) }
    }

    override fun noLink() {
        web2app("noLink: nothing to ingest, the splash stops waiting")
        firstLink.complete(Unit)
    }

    override suspend fun awaitFirstLink() {
        if (prefs.webFunnelUserId() != null) return
        firstLink.await()
    }

    override suspend fun cancellationUrl(base: String?, attributeOverride: String?): String? {
        if (!_isWebUser.value) return null
        val trimmed = base?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return null
        val fpid = adapty.funnelFoxProfileId(attributeOverride) ?: prefs.webFunnelUserId() ?: return null
        web2app("cancellationUrl: base=$trimmed fpid=$fpid")
        val separator = if (trimmed.contains('?')) "&" else "?"
        return trimmed + separator + FPID_QUERY + "=" + java.net.URLEncoder.encode(fpid, "UTF-8")
    }

    override suspend fun unlink() = mutex.withLock {
        val erased = prefs.webFunnelUserId() ?: return@withLock
        prefs.setDeletedWebFunnelUserId(erased)
        prefs.clearWebFunnelIdentity()
        syncVault()
        _isWebUser.value = false
        identified = null
        // The erased identity was the analytics user id: whatever comes next is the device again.
        analytics.setUserId(prefs.getOrCreateStableUserId(null))
        web2app("unlink: userId=$erased erased -> isWebUser=false")
    }

    /**
     * Mirrors the preferences into the vault, off the link path — Play services can take seconds
     * and neither the splash nor the gate waits for it. Each run writes what the preferences say
     * at that moment, so the order the runs happen in does not matter.
     */
    private fun syncVault() {
        scope.launch {
            vaultMutex.withLock {
                val userId = prefs.webFunnelUserId()
                if (userId != null) vault.save(WebFunnelPayload(userId, prefs.webFunnelEmail())) else vault.clear()
            }
        }
    }

    private suspend fun runLink(payload: WebFunnelPayload, source: String) = mutex.withLock {
        if (isReplayOfDeleted(source, payload.userId, prefs.deletedWebFunnelUserId())) {
            web2app("ignored(source=$source): userId=${payload.userId} was deleted with the account")
            firstLink.complete(Unit)
            return@withLock
        }
        prefs.setDeletedWebFunnelUserId(null)
        val isNewIdentity = prefs.webFunnelUserId() != payload.userId ||
            (payload.email != null && prefs.webFunnelEmail() != payload.email)
        prefs.setWebFunnelIdentity(userId = payload.userId, email = payload.email ?: prefs.webFunnelEmail())
        syncVault()
        _isWebUser.value = true
        web2app("stored: userId=${payload.userId} email=${payload.email} new=$isNewIdentity -> isWebUser=true")
        if (isNewIdentity) {
            identified = null
            analytics.logEvent(Event.web_funnel_linked, mapOf("source" to source, "has_email" to (payload.email != null)))
        }
        reportToAnalytics(payload, source, isNewIdentity)
        identify(payload)
        // Only now: the splash may route, and it must see the flag and, where the network allowed
        // it, the plan too.
        firstLink.complete(Unit)
    }

    /**
     * Makes the buyer findable in analytics (LOVAN-24). The user id is the funnel's own
     * `user_id` — the same string Adapty is identified with below — so FunnelFox, Adapty and
     * Amplitude all name this person identically and no join table is needed.
     *
     * The id and properties are re-stated on every launch, not only on a new identity: they are
     * cheap, idempotent, and a profile that was created before the link arrived would otherwise
     * keep the device-only identity forever. The `web2app_open` event is the opposite — it marks
     * an arrival, so it fires only when the identity is actually new.
     */
    private fun reportToAnalytics(payload: WebFunnelPayload, source: String, isNewIdentity: Boolean) {
        analytics.setUserId(payload.userId)
        analytics.setUserProperties(mapOf("acquisition_source" to ACQUISITION_SOURCE) + campaign)
        web2app("analytics: setUserId=${payload.userId} props=${mapOf("acquisition_source" to ACQUISITION_SOURCE) + campaign} web2app_open=$isNewIdentity")
        if (isNewIdentity) {
            analytics.logEvent(Event.web2app_open, mapOf("source" to source) + campaign)
        }
    }

    /**
     * Identifies Adapty with the web identity, once per launch per identity.
     *
     * **By the `user_id`, not the email — and this is the one line to revisit.** FunnelFox puts its
     * own generated id into Adapty's Customer User ID (team Web2App doc §3.5; the LOVAN-24
     * description has a link carrying only `user_id`), so identifying by the email would miss the
     * web profile and silently create an empty one instead. Adapty's public docs say the opposite
     * — the checkout email by default — so the value is evidently configurable per FunnelFox
     * project, and which one Lovence's funnel sends is still being confirmed with the PM. If the
     * answer comes back "the email", swap the argument here; nothing else changes. Do not identify
     * twice as a hedge: the wrong one leaves a junk profile behind.
     */
    private suspend fun identify(payload: WebFunnelPayload) {
        val identity = payload.userId
        if (identified == identity) return
        val ok = try {
            adapty.identify(identity).isSuccess
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            false
        }
        if (ok) identified = identity
        web2app("adapty: identify($identity) ok=$ok")
        analytics.logEvent(Event.web_funnel_identified, mapOf("ok" to ok))
    }

    private companion object {
        const val FPID_QUERY = "fpid"
        const val SOURCE_STORED = "stored"

        /** `acquisition_source` user property, so web2app buyers are one filter away in Amplitude. */
        const val ACQUISITION_SOURCE = "funnelfox"
    }
}
