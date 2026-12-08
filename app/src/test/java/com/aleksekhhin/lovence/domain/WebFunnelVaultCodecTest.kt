package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelPayload
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelVaultCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * What Block Store holds between installs. The bytes come back from outside the app, so whatever
 * does not decode into a usable identity must decode into nobody rather than into a buyer.
 */
class WebFunnelVaultCodecTest {
    @Test fun `an identity survives the round trip`() {
        val both = WebFunnelPayload("ff-1", "a+b@c.co")
        assertEquals(both, WebFunnelVaultCodec.decode(WebFunnelVaultCodec.encode(both)))
        val idOnly = WebFunnelPayload("ff-2", null)
        assertEquals(idOnly, WebFunnelVaultCodec.decode(WebFunnelVaultCodec.encode(idOnly)))
    }

    @Test fun `nothing usable decodes to nobody`() {
        assertNull(WebFunnelVaultCodec.decode(null))
        assertNull(WebFunnelVaultCodec.decode(ByteArray(0)))
        assertNull(WebFunnelVaultCodec.decode("not json".toByteArray()))
        assertNull(WebFunnelVaultCodec.decode("""{"user_id":"{{user.id}}"}""".toByteArray()))
    }
}
