package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.clarity.ClarityContent
import com.aleksekhhin.lovence.domain.clarity.ClarityResults
import com.aleksekhhin.lovence.domain.clarity.ResultKind
import com.aleksekhhin.lovence.domain.clarity.optionId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClarityResultsTest {
    @Test fun `option ids match the iOS convention`() { assertEquals("i'm_not_sure", optionId("I'm not sure")); assertEquals("they_replied_warmly", optionId("They replied warmly")) }

    @Test fun `fourteen days, 5 to 13 have screens, the rest are hand-built`() {
        assertEquals(14, ClarityContent.days.size)
        assertEquals(listOf(1, 2, 3, 4, 14), ClarityContent.days.filter { it.isHandBuilt }.map { it.index })
    }

    @Test fun `day 3 fear beats love`() {
        val a = mapOf("day3ReconnectionReasons" to listOf("i'm_scared_of_being_alone", "i_miss_how_they_made_me_feel", "i_genuinely_love_them"))
        assertEquals("Fear of Loss", ClarityResults.content(ResultKind.Day3, a).title)
    }

    @Test fun `a stated boundary blocks day 12`() {
        val a = mapOf("day5BoundaryRequest" to listOf("yes"))
        assertFalse(ClarityResults.contactAllowed(a))
        assertEquals("Not Sending Is Also a Choice", ClarityResults.content(ResultKind.Day12Message, a).title)
    }

    @Test fun `ready and allowed gets the one message, apology variant`() {
        val a = mapOf("day5BoundaryRequest" to listOf("no"), "day5Blocked" to listOf("no"), "day11RequestedNoContact" to listOf("no"), "day11Blocked" to listOf("no"),
            "day11AcceptNoResponse" to listOf("yes"), "day11AcceptDirectRejection" to listOf("yes"), "day11StopAfterOneMessage" to listOf("yes"), "day9ContactReason" to listOf("i_want_to_apologize"))
        assertTrue(ClarityResults.reconnectionReady(a))
        val c = ClarityResults.content(ResultKind.Day12Message, a)
        assertEquals("One Message. That's It.", c.title); assertTrue(c.paragraphs[1].startsWith("Hi, [Name]. I've thought about what happened"))
    }

    @Test fun `reciprocity needs three positives and no negatives`() {
        assertEquals("strong", ClarityResults.day8Type(mapOf("day8ReciprocitySignals" to listOf("contacted_me_first", "asked_about_my_life", "responded_warmly"))))
        assertEquals("low", ClarityResults.day8Type(mapOf("day8ReciprocitySignals" to listOf("contacted_me_first", "asked_about_my_life", "responded_warmly", "ignored_me"))))
        assertEquals("mixed", ClarityResults.day8Type(mapOf("day8ReciprocitySignals" to listOf("responded_briefly"))))
    }
}
