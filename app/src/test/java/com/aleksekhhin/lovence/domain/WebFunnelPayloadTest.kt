package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The web2app identity parser. Two things here are worth a test rather than a reading:
 *
 *  - **an unfilled OneLink placeholder must not become an id.** `{{user.id}}` arriving verbatim
 *    would otherwise be stored as one shared identity, and every web buyer would be identified
 *    into the same Adapty profile.
 *  - **the attribution keys**, which the team's Web2App doc names as the single place where a
 *    mistake silently breaks FunnelFox — nothing crashes, the buyer just sees a paywall.
 */
class WebFunnelPayloadTest {
    @Test fun `the deep_link_value JSON is the primary shape`() {
        val payload = WebFunnelPayload.from(
            mapOf("pid" to "fnlfx", "deep_link_value" to """{"user_id":"ff-123","email":"buyer@example.com"}"""),
        )
        assertEquals(WebFunnelPayload("ff-123", "buyer@example.com"), payload)
    }

    @Test fun `a percent-encoded deep_link_value is decoded`() {
        val raw = "%7B%22user_id%22%3A%22ff-9%22%2C%22email%22%3A%22b%40e.com%22%7D"
        assertEquals(WebFunnelPayload("ff-9", "b@e.com"), WebFunnelPayload.fromDeepLinkValue(raw))
    }

    @Test fun `a numeric user_id is accepted without gaining a decimal point`() {
        assertEquals(WebFunnelPayload("4210", null), WebFunnelPayload.fromDeepLinkValue("""{"user_id":4210}"""))
    }

    @Test fun `the flat ffkey parameters are the fallback`() {
        val payload = WebFunnelPayload.from(mapOf("ffkey" to "ff-7", "email" to "b%40e.com"))
        assertEquals(WebFunnelPayload("ff-7", "b@e.com"), payload)
    }

    @Test fun `a flat user_id outside the JSON is not trusted`() {
        // Any attribution link can carry a user_id; only the funnel's own JSON or ffkey counts.
        assertNull(WebFunnelPayload.from(mapOf("pid" to "fnlfx", "user_id" to "someone-elses")))
    }

    @Test fun `an unfilled placeholder is rejected, in either shape`() {
        assertNull(WebFunnelPayload.fromDeepLinkValue("""{"user_id":"{{user.id}}"}"""))
        assertNull(WebFunnelPayload.from(mapOf("ffkey" to "{{user.id}}", "email" to "{{email}}")))
        assertNull(WebFunnelPayload.fromDeepLinkValue("""{"user_id":"null"}"""))
        assertNull(WebFunnelPayload.fromDeepLinkValue("""{"user_id":""}"""))
        assertNull(WebFunnelPayload.fromDeepLinkValue("not json"))
        assertNull(WebFunnelPayload.fromDeepLinkValue(null))
    }

    @Test fun `an id with whitespace or past the length limit is rejected`() {
        assertNull(WebFunnelPayload.fromDeepLinkValue("""{"user_id":"two words"}"""))
        assertNull(WebFunnelPayload.fromDeepLinkValue("""{"user_id":"${"x".repeat(129)}"}"""))
        assertEquals("x".repeat(128), WebFunnelPayload.fromDeepLinkValue("""{"user_id":"${"x".repeat(128)}"}""")?.userId)
    }

    @Test fun `an email without an at sign is dropped, the id survives`() {
        assertEquals(WebFunnelPayload("ff-1", null), WebFunnelPayload.fromDeepLinkValue("""{"user_id":"ff-1","email":"null"}"""))
    }

    @Test fun `campaign fields are read from the funnel's names and from AppsFlyer's`() {
        // As the live Lovence funnel writes them into the OneLink.
        val fromLink = WebFunnelPayload.campaign(
            mapOf(
                "campaign_id" to "c-1", "adset_id" to "as-1", "utm_campaign" to "winter",
                "no_adset" to "lookalike", "original_url_ad" to "ad-7",
            ),
        )
        assertEquals(
            mapOf("campaign_id" to "c-1", "adset_id" to "as-1", "utm_campaign" to "winter", "adset" to "lookalike", "ad" to "ad-7"),
            fromLink,
        )

        // As AppsFlyer hands the same campaign back in conversion data.
        assertEquals(
            mapOf("utm_campaign" to "winter", "adset" to "lookalike", "ad" to "ad-7"),
            WebFunnelPayload.campaign(mapOf("c" to "winter", "af_adset" to "lookalike", "af_ad" to "ad-7")),
        )

        // An unfilled placeholder is not a campaign name, and an absent field is simply absent —
        // neither should be reported as if it were real.
        assertEquals(emptyMap<String, String>(), WebFunnelPayload.campaign(mapOf("utm_campaign" to "{{campaign.name}}")))
        assertEquals(emptyMap<String, String>(), WebFunnelPayload.campaign(emptyMap()))
    }

    @Test fun `the attribution keys decide what counts as a web funnel click`() {
        assertTrue(WebFunnelPayload.isWebFunnelClick(mapOf("pid" to "fnlfx")))
        assertTrue(WebFunnelPayload.isWebFunnelClick(mapOf("media_source" to "fnlfx")))
        assertTrue(WebFunnelPayload.isWebFunnelClick(mapOf("af_pid" to "FNLFX")))   // case-insensitive
        // An ffkey counts even left unfilled: the link is still the web2app hand-off.
        assertTrue(WebFunnelPayload.isWebFunnelClick(mapOf("ffkey" to "{{user.id}}")))
        assertFalse(WebFunnelPayload.isWebFunnelClick(mapOf("pid" to "facebook", "deep_link_value" to "x")))
        assertFalse(WebFunnelPayload.isWebFunnelClick(emptyMap()))
    }

    @Test fun `a plus in the email is a plus, not a space`() {
        // name+tag@ addresses are common; URL-decoding the value as a form field would eat the plus.
        assertEquals("a+b@c.co", WebFunnelPayload.from(mapOf("ffkey" to "ff-1", "email" to "a+b@c.co"))?.email)
        assertEquals("a+b@c.co", WebFunnelPayload.from(mapOf("ffkey" to "ff-1", "email" to "a%2Bb%40c.co"))?.email)
        assertEquals("a+b@c.co", WebFunnelPayload.fromDeepLinkValue("""{"user_id":"ff-1","email":"a+b@c.co"}""")?.email)
    }

    @Test fun `attribution loses the identity keys and nothing else`() {
        val data = mapOf<String, Any>(
            "media_source" to "fnlfx", "campaign_id" to "c-7",
            "deep_link_value" to """{"user_id":"ff-1","email":"a@b.co"}""",
            "ffkey" to "ff-1", "user_id" to "ff-1", "email" to "a@b.co",
        )
        assertEquals(mapOf<String, Any>("media_source" to "fnlfx", "campaign_id" to "c-7"), WebFunnelPayload.withoutIdentity(data))
    }

    @Test fun `organic data passes through whole`() {
        val data = mapOf<String, Any>("af_status" to "Organic", "is_first_launch" to true)
        assertEquals(data, WebFunnelPayload.withoutIdentity(data))
    }
}
