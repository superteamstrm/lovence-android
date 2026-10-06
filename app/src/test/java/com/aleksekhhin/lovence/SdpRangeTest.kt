package com.aleksekhhin.lovence

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every .sdp literal must stay in -60..600 and every .ssp in 1..100 (sdp-compose's resolvable ranges). */
class SdpRangeTest {
    private val src get() = File("src/main/java").walkTopDown().filter { it.extension == "kt" }

    @Test fun `sdp literals stay inside the resolvable range`() {
        val bad = src.flatMap { f -> Regex("""\(?(-?\d+)\)?\.sdp\b""").findAll(f.readText()).map { f.name to it.groupValues[1].toInt() } }
            .filter { it.second !in -60..600 }.toList()
        assertTrue("out of range: $bad", bad.isEmpty())
    }

    @Test fun `ssp literals stay inside 1 to 100`() {
        val bad = src.flatMap { f -> Regex("""(\d+)\.ssp\b""").findAll(f.readText()).map { f.name to it.groupValues[1].toInt() } }
            .filter { it.second !in 1..100 }.toList()
        assertTrue("out of range: $bad", bad.isEmpty())
    }
}
