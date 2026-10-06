package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.programs.ProgramCatalog
import com.aleksekhhin.lovence.domain.programs.ProgramKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The shipped assets parse and carry the content the screens rely on. */
class ProgramCatalogTest {
    private fun load() = ProgramCatalog.load { File("src/main/assets/content/$it.json").readText() }

    @Test fun `six courses, two 30-day programs`() {
        load()
        assertEquals(6, ProgramCatalog.courses.size)
        assertEquals(30, ProgramCatalog.recovery.units.size)
        assertEquals(30, ProgramCatalog.ready.units.size)
        assertTrue(ProgramCatalog.ready.exploreOnly)
        assertEquals(ProgramKind.Daily, ProgramCatalog.recovery.kind)
    }

    @Test fun `every unit has a title and the course lessons have text`() {
        load()
        ProgramCatalog.all.flatMap { it.units }.forEach { assertTrue(it.title.isNotBlank()) }
        ProgramCatalog.courses.flatMap { it.units }.forEach { assertTrue("${it.title} has body", !it.body.isNullOrBlank()) }
        ProgramCatalog.recovery.units.forEach { assertTrue(it.mission != null && it.why != null && it.takeaways != null) }
    }
}
