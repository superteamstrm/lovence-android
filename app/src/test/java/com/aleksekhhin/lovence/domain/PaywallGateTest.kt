package com.aleksekhhin.lovence.domain

import com.adapty.models.AdaptyFlow
import com.aleksekhhin.lovence.domain.adapty.FlowCache
import com.aleksekhhin.lovence.domain.adapty.Admission
import com.aleksekhhin.lovence.domain.adapty.PaywallGate
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.SubscriptionState
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.adapty.FfConfig
import com.aleksekhhin.lovence.domain.adapty.GeneralConfig
import com.aleksekhhin.lovence.domain.adapty.parseGeneralConfig
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The gate decides whether a token-spending feature runs or meets a paywall. Getting it wrong is
 * expensive in both directions: too strict and a paying user is blocked, too loose and the
 * per-request bill is handed out for free.
 */
class PaywallGateTest {
    private class FakeSubscription(subscribed: Boolean, free: Boolean = false) : SubscriptionStateRepository {
        override val state = MutableStateFlow(SubscriptionState(isSubscribed = subscribed, isKnown = true))
        override val config = MutableStateFlow(GeneralConfig(freeAccess = free))
        override fun start() = Unit
        override suspend fun refreshAccessConfig() = Unit
    }

    /** `AdaptyFlow` cannot be built in a unit test, and the gate only ever asks whether one exists. */
    private class FakeFlows(private val available: Set<Placement>) : FlowCache {
        override fun prefetch() = Unit
        override suspend fun flow(placement: Placement): AdaptyFlow? = null
        override suspend fun isAvailable(placement: Placement) = placement in available
    }

    /** The gate only ever reads the flag; linking and the cancel URL are the repository's own tests. */
    private class FakeWebFunnel(webUser: Boolean) : WebFunnelRepository {
        override val isWebUser = MutableStateFlow(webUser)
        override val userId: String? = if (webUser) "ff-1" else null
        override fun start() = Unit
        override fun link(parameters: Map<String, Any?>, source: String) = Unit
        override fun noLink() = Unit
        override suspend fun awaitFirstLink() = Unit
        override suspend fun cancellationUrl(base: String?, attributeOverride: String?): String? = null
        override suspend fun unlink() = Unit
    }

    private fun gate(subscribed: Boolean, available: Set<Placement>, free: Boolean = false, webUser: Boolean = false) =
        PaywallGate(FakeSubscription(subscribed, free), FakeFlows(available), FakeWebFunnel(webUser))

    @Test fun `a subscriber never meets the paywall`() = runTest {
        val g = gate(subscribed = true, available = setOf(Placement.LovePalm, Placement.Main))
        assertEquals(Admission.Open, g.admit(Placement.LovePalm))
        assertEquals(Admission.Open, g.admit(Placement.FlirtOne))
    }

    @Test fun `a free user meets the feature's own placement when it exists`() = runTest {
        val g = gate(subscribed = false, available = setOf(Placement.LovePalm, Placement.FlirtOne, Placement.Main))
        assertEquals(Admission.Paywall(Placement.LovePalm), g.admit(Placement.LovePalm))
        assertEquals(Admission.Paywall(Placement.FlirtOne), g.admit(Placement.FlirtOne))
    }

    @Test fun `a missing feature placement falls back rather than opening for free`() = runTest {
        val g = gate(subscribed = false, available = setOf(Placement.Main))
        assertEquals(Admission.Paywall(Placement.Main), g.admit(Placement.LovePalm))
        assertEquals(Admission.Paywall(Placement.Main), g.admit(Placement.FlirtOne))
    }

    @Test fun `the review audience's free access skips the paywall without a subscription`() = runTest {
        val g = gate(subscribed = false, available = setOf(Placement.LovePalm, Placement.Main), free = true)
        assertEquals(Admission.Open, g.admit(Placement.LovePalm))
        assertEquals(Admission.Open, g.admit(Placement.FlirtOne))
    }

    @Test fun `a web2app buyer skips the paywall before Adapty has confirmed anything`() = runTest {
        // isSubscribed is deliberately false: this is the window between the deeplink and
        // premium_web landing on the profile, and the window that never closes when the product
        // in billing carries no custom access level.
        val g = gate(subscribed = false, available = setOf(Placement.LovePalm, Placement.Main), webUser = true)
        assertEquals(Admission.Open, g.admit(Placement.LovePalm))
        assertEquals(Admission.Open, g.admit(Placement.FlirtOne))
    }

    @Test fun `ff_config is read with iOS's key names, and its show flags default to on`() {
        val live = parseGeneralConfig(
            """{"review":{"free_access":false},"settings":{"web_subscription":true},
               "ff_config":{"ff_cancel_link":"https://quiz.example.com/cancellation","ff_web_support":"web@example.com",
               "web_show_support":true,"web_show_manage_sub":false,"ff_fpid_attribute":"custom_fpid"}}""",
        )
        assertEquals("https://quiz.example.com/cancellation", live.ff.cancelLink)
        assertEquals("web@example.com", live.ff.supportEmail)
        assertEquals(true, live.ff.showSupport)
        assertEquals(false, live.ff.showManageSubscription)
        assertEquals("custom_fpid", live.ff.fpidAttribute)

        // No ff_config at all, or an empty one: blank values hide their own rows, and the flags
        // stay on so a configured row is never hidden by an omitted key.
        assertEquals(FfConfig(), parseGeneralConfig("""{"review":{"free_access":false}}""").ff)
        assertEquals(FfConfig(), parseGeneralConfig("""{"ff_config":{}}""").ff)
        // A show flag typed as a string still counts, either way.
        assertEquals(false, parseGeneralConfig("""{"ff_config":{"web_show_support":"false"}}""").ff.showSupport)
        // Anything unreadable leaves the default rather than flipping a row.
        assertEquals(true, parseGeneralConfig("""{"ff_config":{"web_show_support":"maybe"}}""").ff.showSupport)
    }

    @Test fun `free access reads as false unless the config says so explicitly, and an unused settings block is ignored`() {
        val live = parseGeneralConfig("""{"review":{"free_access":true},"settings":{"web_subscription":true}}""")
        assertEquals(GeneralConfig(freeAccess = true), live)
        // what is actually in the dashboard today, for both audiences
        assertEquals(GeneralConfig(), parseGeneralConfig("""{"review":{"free_access":false},"settings":{"web_subscription":false}}"""))
        // a boolean typed into a string field still counts
        assertEquals(true, parseGeneralConfig("""{"review":{"free_access":"true"}}""").freeAccess)
        // everything that is not an explicit true must not change behaviour
        assertEquals(GeneralConfig(), parseGeneralConfig("""{"review":{}}"""))        // key missing
        assertEquals(GeneralConfig(), parseGeneralConfig("""{"other":{"x":1}}"""))    // block missing
        assertEquals(GeneralConfig(), parseGeneralConfig("not json at all"))        // typo in the dashboard
        assertEquals(GeneralConfig(), parseGeneralConfig("{}"))
        assertEquals(GeneralConfig(), parseGeneralConfig("""{"review":{"free_access":"yes"}}"""))
    }

    @Test fun `with no paywall to show a paid request does not run`() = runTest {
        // Neither the feature's placement nor its fallback could be loaded (offline at launch, a
        // dashboard mistake). Every gated feature spends money per use, so "nothing to sell with"
        // must not turn into "free" — iOS refuses the same way (`requiresSubscription`).
        val g = gate(subscribed = false, available = emptySet())
        assertEquals(Admission.Closed, g.admit(Placement.LovePalm))
        assertEquals(Admission.Closed, g.admit(Placement.FlirtOne))
        assertEquals(Admission.Closed, g.admit(Placement.Portrait))
    }

    @Test fun `the sketch is gated like the other paid requests`() = runTest {
        assertEquals(Admission.Paywall(Placement.Portrait), gate(subscribed = false, available = setOf(Placement.Portrait, Placement.Main)).admit(Placement.Portrait))
        // `portrait` is not in the dashboard yet: the main paywall stands in.
        assertEquals(Admission.Paywall(Placement.Main), gate(subscribed = false, available = setOf(Placement.Main)).admit(Placement.Portrait))
        assertEquals(Admission.Open, gate(subscribed = true, available = emptySet()).admit(Placement.Portrait))
        assertEquals(Admission.Open, gate(subscribed = false, available = emptySet(), webUser = true).admit(Placement.Portrait))
    }
}
