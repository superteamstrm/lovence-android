package com.aleksekhhin.lovence

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fonts ship in the APK; a font-provider descriptor blocks the main thread at startup (see CLAUDE.md). */
class NoDownloadableFontsTest {
    @Test fun `no font provider descriptors`() {
        val res = File("src/main/res")
        val hits = res.walkTopDown().filter { it.extension == "xml" }.filter { it.readText().contains("fontProviderAuthority") }.toList()
        assertTrue("downloadable fonts found: $hits", hits.isEmpty())
        assertTrue(File(res, "font/inter.ttf").exists() && File(res, "font/playfair_display.ttf").exists())
    }
}
