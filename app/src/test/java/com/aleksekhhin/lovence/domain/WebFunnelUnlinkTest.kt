package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import com.aleksekhhin.lovence.domain.webfunnel.isReplayOfDeleted
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Delete Account unlinks a web2app buyer, and the link must not come back by itself: AppsFlyer
 * re-delivers the install's conversion data on every launch, identity included. Only that replay
 * is refused — a link the person taps again is their own decision to come back.
 */
class WebFunnelUnlinkTest {
    @Test fun `install data does not bring a deleted buyer back`() =
        assertTrue(isReplayOfDeleted(WebFunnelRepository.SOURCE_CONVERSION, "ff-1", deletedUserId = "ff-1"))

    @Test fun `nor does a copy of them left in Block Store`() =
        assertTrue(isReplayOfDeleted(WebFunnelRepository.SOURCE_RESTORED, "ff-1", deletedUserId = "ff-1"))

    @Test fun `a fresh tap on the link does`() {
        assertFalse(isReplayOfDeleted("deeplink", "ff-1", deletedUserId = "ff-1"))
        assertFalse(isReplayOfDeleted("uri", "ff-1", deletedUserId = "ff-1"))
        assertFalse(isReplayOfDeleted("debug", "ff-1", deletedUserId = "ff-1"))
    }

    @Test fun `another buyer's install data links as usual`() {
        assertFalse(isReplayOfDeleted(WebFunnelRepository.SOURCE_CONVERSION, "ff-2", deletedUserId = "ff-1"))
        assertFalse(isReplayOfDeleted(WebFunnelRepository.SOURCE_CONVERSION, "ff-1", deletedUserId = null))
    }
}
