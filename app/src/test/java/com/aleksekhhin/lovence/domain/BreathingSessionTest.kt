package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.sos.BreathPhase
import com.aleksekhhin.lovence.domain.sos.BreathingSession
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BreathingSessionTest {
    @Test fun `phases run In Hold Out Hold at 4 s each and count rounds`() = runTest {
        val s = BreathingSession(backgroundScope)
        s.start()
        assertEquals(BreathPhase.In, s.state.value.phase); assertEquals(4, s.state.value.secondsLeft)
        advanceTimeBy(4_001); assertEquals(BreathPhase.HoldFull, s.state.value.phase)
        advanceTimeBy(4_000); assertEquals(BreathPhase.Out, s.state.value.phase)
        advanceTimeBy(4_000); assertEquals(BreathPhase.HoldEmpty, s.state.value.phase)
        advanceTimeBy(4_000); assertEquals(BreathPhase.In, s.state.value.phase); assertEquals(1, s.state.value.rounds)
        s.stop()
    }

    @Test fun `pause keeps the remaining seconds of the current phase`() = runTest {
        val s = BreathingSession(backgroundScope)
        s.start(); advanceTimeBy(2_500)
        s.pause(); val left = s.state.value.secondsLeft
        advanceTimeBy(10_000); assertEquals(left, s.state.value.secondsLeft); assertFalse(s.state.value.running)
        s.resume(); advanceTimeBy(1_001); assertEquals(left - 1, s.state.value.secondsLeft)
        s.stop()
    }
}
