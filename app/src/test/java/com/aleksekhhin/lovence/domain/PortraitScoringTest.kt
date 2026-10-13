package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.portrait.Archetype
import com.aleksekhhin.lovence.domain.portrait.PortraitCatalog
import com.aleksekhhin.lovence.domain.portrait.PortraitScoring
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PortraitScoringTest {
    @Test fun `all primary answers for one archetype win`() {
        val a = mapOf("q1" to "emotionalSafety", "q2" to "calm", "q3" to "thoughtfulActions", "q4" to "talkCalmly", "q5" to "calmGrounded", "q6" to "closeWithIndependence", "q7" to "consistency")
        assertEquals(Archetype.SteadyAnchor, PortraitScoring.rank(a).first())
        val c = mapOf("q1" to "growingTogether", "q2" to "inspired", "q3" to "affection", "q4" to "takeSpace", "q5" to "curiousAdventurous", "q6" to "plentyOfSpace", "q7" to "opennessToGrowth")
        assertEquals(Archetype.CuriousExplorer, PortraitScoring.rank(c).first())
    }

    @Test fun `ties break by primary count then by question priority never randomly`() {
        // Warm 2+2+1 = 5 (two primaries), Anchor 1+1+2+... mixed: W primaries in q3,q7; A primary in q4; others neutral
        val a = mapOf("q1" to "freedom", "q2" to "inspired", "q3" to "honestWords", "q4" to "talkCalmly", "q5" to "confidentDecisive", "q6" to "plentyOfSpace", "q7" to "emotionalAvailability")
        val r = PortraitScoring.rank(a)
        assertEquals(listOf(Archetype.IndependentEqual, Archetype.WarmConfidant, Archetype.CuriousExplorer, Archetype.SteadyAnchor), r)
        assertEquals(r, PortraitScoring.rank(a))
    }

    @Test fun `content asset has seven questions and four archetypes with five traits each`() {
        PortraitCatalog.load(File("src/main/assets/content/portrait.json").readText())
        assertEquals(7, PortraitCatalog.questions.size)
        Archetype.entries.forEach { a -> val t = PortraitCatalog.text(a); assertEquals(5, t.qualities.size); assertEquals(5, t.healthyLove.size); assertEquals(5, t.redFlags.size) }
        assertEquals(PortraitCatalog.questions.flatMap { it.options }.map { it.id }.toSet(), PortraitScoring.weights.keys)
    }
}
