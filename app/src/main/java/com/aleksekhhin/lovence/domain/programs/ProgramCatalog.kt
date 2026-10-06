package com.aleksekhhin.lovence.domain.programs

import android.content.Context
import com.aleksekhhin.lovence.R
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.ceil

enum class ProgramKind { Daily, Course }

/**
 * One unit of a program: a course lesson or a program day. Copy comes from the iOS repo via
 * `tools/import_ios_content.py` (the JSON files under assets/content) — English only until Android gets translations.
 */
data class Unit(
    val n: Int, val title: String, val subtitle: String? = null, val minutes: Int? = null,
    val why: String? = null, val how: List<Pair<String, String?>> = emptyList(), val lede: String? = null, val eyebrow: String? = null,
    /** Lesson text (paragraphs separated by blank lines; `**bold**` allowed). */
    val body: String? = null,
    val example: String? = null,
    /** Bullet list, one per line. */
    val takeaways: String? = null,
    /** Tonight's mission: title to description. */
    val mission: Pair<String, String>? = null,
)

data class Program(
    val id: String, val name: String, val kind: ProgramKind, val units: List<Unit>, val sticker: Int? = null, val cover: Int? = null,
    val caption: String, val about: String = "", val tagline: String = "",
    /** iOS rule: Ready When You Are is offered on Explore only, never beside a No Contact task on Home. */
    val exploreOnly: Boolean = false,
)

object ProgramCatalog {
    const val MAX_ACTIVE = 3
    const val RECOVERY_ID = "recovery"
    const val READY_ID = "ready"

    lateinit var all: List<Program>
        private set
    val recovery get() = byId(RECOVERY_ID)!!
    val ready get() = byId(READY_ID)!!
    val courses get() = all.filter { it.kind == ProgramKind.Course }
    fun byId(id: String) = all.firstOrNull { it.id == id }

    fun load(context: Context) = load { context.assets.open("content/$it.json").bufferedReader().readText() }

    fun load(read: (String) -> String) {
        val json = Json { ignoreUnknownKeys = true }
        val courses = json.decodeFromString<CoursesDto>(read("courses")).courses.map { it.toProgram() }
        val recovery = json.decodeFromString<RecoveryDto>(read("recovery_journey")).toProgram()
        val ready = json.decodeFromString<ReadyDto>(read("ready_when_you_are")).toProgram()
        all = listOf(recovery) + courses + ready
    }

    // ---- DTOs (the JSON shapes written by the import script) ----
    @Serializable private data class CoursesDto(val courses: List<CourseDto>)
    @Serializable private data class CourseDto(val id: String, val title: String, val about: String, val image: String, val steps: List<StepDto>)
    @Serializable private data class StepDto(val title: String, val units: List<CourseUnitDto>)
    @Serializable private data class CourseUnitDto(val kind: String, val seconds: Int, val title: String, val content: String)

    @Serializable private data class RecoveryDto(val days: List<RecoveryDayDto>)
    @Serializable private data class RecoveryDayDto(val day: Int, val level: String, val lesson: RecoveryLessonDto, val mission: RecoveryMissionDto)
    @Serializable private data class RecoveryLessonDto(val title: L, val focus: L, val concept: L, val example: L, val takeaways: L)
    @Serializable private data class RecoveryMissionDto(val type: String, val title: L, val description: L)

    @Serializable private data class ReadyDto(val days: List<ReadyDayDto>)
    @Serializable private data class ReadyDayDto(val day: Int, val title: L, val minutes: Int, val xp: Int, val article: L, val missions: List<ReadyMissionDto>, val success: L, val quest: L)
    @Serializable private data class ReadyMissionDto(val kind: String, val title: L)

    private fun L.en() = this["en"] ?: values.firstOrNull() ?: ""

    private fun CourseDto.toProgram(): Program {
        val units = steps.flatMapIndexed { si, s -> s.units.map { u -> Triple(si, s, u) } }.mapIndexed { i, (_, s, u) ->
            Unit(i + 1, u.title, subtitle = s.title, minutes = ceil(u.seconds / 60.0).toInt().coerceAtLeast(1), body = u.content, eyebrow = u.kind.replaceFirstChar { it.uppercase() })
        }
        val minutes = steps.sumOf { s -> s.units.sumOf { it.seconds } } / 60
        return Program(id, title, ProgramKind.Course, units, sticker = STICKERS[id], cover = COVERS[id], caption = "${units.size} steps · $minutes min", about = about)
    }

    private fun RecoveryDto.toProgram() = Program(
        RECOVERY_ID, "Recovery Journey", ProgramKind.Daily,
        days.sortedBy { it.day }.map { d ->
            Unit(d.day, d.lesson.title.en(), lede = d.lesson.focus.en(), minutes = 5, eyebrow = "Day ${d.day} · ${LEVELS[d.level] ?: d.level}",
                why = d.lesson.concept.en(), example = d.lesson.example.en(), takeaways = d.lesson.takeaways.en(), mission = d.mission.title.en() to d.mission.description.en())
        },
        sticker = R.drawable.fig_rebuilding, caption = "30 days · one lesson and one mission a day", about = "Thirty short lessons about what the pull toward your ex is made of, each with one small mission for the evening.",
        tagline = "One short lesson and one mission each evening: stabilise, understand, rebuild, move forward.",
    )

    private fun ReadyDto.toProgram() = Program(
        READY_ID, "Ready When You Are", ProgramKind.Daily,
        days.sortedBy { it.day }.map { d ->
            Unit(d.day, d.title.en(), minutes = d.minutes, eyebrow = "Day ${d.day} · ${d.minutes} min", body = d.article.en(),
                how = d.missions.map { it.title.en() to null }, mission = "Quest" to d.quest.en(), takeaways = d.success.en())
        },
        sticker = R.drawable.fig_ready_when_you_are, caption = "30 days · a short mission a day", about = "For when dating is back on the table: thirty small missions about knowing what you want and saying it.", exploreOnly = true,
    )

    private val LEVELS = mapOf("stabilize" to "Stabilise", "understandYourself" to "Understand yourself", "rebuildYourself" to "Rebuild yourself", "moveForward" to "Move forward")
    // Art: the prototype drew covers for three of these; the other three reuse the closest sticker until the Figma pass.
    private val COVERS = mapOf("managing_stress" to R.drawable.cover_easing_stress, "sleeping_guide" to R.drawable.cover_better_sleep, "next_life_chapter" to R.drawable.cover_rebuilding, "morning_routine" to R.drawable.cover_thriving, "how_to_be_understood" to R.drawable.cover_thriving, "setting_boundaries" to R.drawable.cover_thriving)
    private val STICKERS = mapOf("managing_stress" to R.drawable.fig_breathe, "sleeping_guide" to R.drawable.fig_better_sleep, "next_life_chapter" to R.drawable.fig_rebuilding, "morning_routine" to R.drawable.fig_morning_reset, "how_to_be_understood" to R.drawable.fig_find_the_words, "setting_boundaries" to R.drawable.fig_no_contact)
}
private typealias L = Map<String, String>
