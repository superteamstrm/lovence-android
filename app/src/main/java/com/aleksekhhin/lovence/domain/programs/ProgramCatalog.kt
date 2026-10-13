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

    /**
     * The names, captions and level labels of the two 30-day programs are the app's own copy, not content —
     * they live in `strings.xml` so they translate with the rest of the UI. Tests load without a Context and
     * fall back to the English defaults in [CatalogStrings].
     */
    var strings: CatalogStrings = CatalogStrings(); private set

    fun load(context: Context) {
        strings = CatalogStrings(
            recoveryName = context.getString(R.string.cat_recovery_name),
            recoveryCaption = context.getString(R.string.cat_recovery_caption),
            recoveryAbout = context.getString(R.string.cat_recovery_about),
            recoveryTagline = context.getString(R.string.cat_recovery_tagline),
            readyName = context.getString(R.string.cat_ready_name),
            readyCaption = context.getString(R.string.cat_ready_caption),
            readyAbout = context.getString(R.string.cat_ready_about),
            quest = context.getString(R.string.cat_quest),
            dayLabel = { n -> context.getString(R.string.cat_day_n, n) },
            minutesLabel = { n -> context.getString(R.string.cat_minutes, n) },
            stepsCaption = { steps, minutes -> context.getString(R.string.cat_steps_minutes, steps, minutes) },
            levels = mapOf(
                "stabilize" to context.getString(R.string.cat_level_stabilise),
                "understandYourself" to context.getString(R.string.cat_level_understand),
                "rebuildYourself" to context.getString(R.string.cat_level_rebuild),
                "moveForward" to context.getString(R.string.cat_level_forward),
            ),
        )
        load { context.assets.open("content/$it.json").bufferedReader().readText() }
    }

    fun load(read: (String) -> String) {
        val json = Json { ignoreUnknownKeys = true }
        val courses = json.decodeFromString<CoursesDto>(read("courses")).courses.map { it.toProgram() }
        val recovery = json.decodeFromString<RecoveryDto>(read("recovery_journey")).toProgram()
        val ready = json.decodeFromString<ReadyDto>(read("ready_when_you_are")).toProgram()
        all = listOf(recovery) + courses + ready
    }

    // ---- DTOs (the JSON shapes written by the import script) ----
    @Serializable private data class CoursesDto(val courses: List<CourseDto>)
    @Serializable private data class CourseDto(val id: String, val title: L, val about: L, val image: String, val steps: List<StepDto>)
    @Serializable private data class StepDto(val title: L, val units: List<CourseUnitDto>)
    @Serializable private data class CourseUnitDto(val kind: String, val seconds: Int, val title: L, val content: L)

    @Serializable private data class RecoveryDto(val days: List<RecoveryDayDto>)
    @Serializable private data class RecoveryDayDto(val day: Int, val level: String, val lesson: RecoveryLessonDto, val mission: RecoveryMissionDto)
    @Serializable private data class RecoveryLessonDto(val title: L, val focus: L, val concept: L, val example: L, val takeaways: L)
    @Serializable private data class RecoveryMissionDto(val type: String, val title: L, val description: L)

    @Serializable private data class ReadyDto(val days: List<ReadyDayDto>)
    @Serializable private data class ReadyDayDto(val day: Int, val title: L, val minutes: Int, val xp: Int, val article: L, val missions: List<ReadyMissionDto>, val success: L, val quest: L)
    @Serializable private data class ReadyMissionDto(val kind: String, val title: L)

    /**
     * The content JSONs carry every language the iOS app has, keyed the way iOS writes them
     * (`en`, `pt-BR`, `zh-Hans`, `es-MX`). Resolve the device language against that, widest match first,
     * and fall back to English — the same order `values-xx` resources use, so copy and content agree.
     */
    private fun L.loc(): String {
        val l = java.util.Locale.getDefault()
        // Java still reports the legacy codes for these three; the content files use the modern ones.
        val lang = when (val raw = l.language.lowercase()) { "iw" -> "he"; "in" -> "id"; "ji" -> "yi"; else -> raw }
        val script = l.script          // "Hans" / "Hant", empty on most locales
        val region = l.country.uppercase()
        val candidates = buildList {
            if (script.isNotEmpty() && region.isNotEmpty()) add("$lang-$script-$region")
            if (script.isNotEmpty()) add("$lang-$script")
            if (region.isNotEmpty()) add("$lang-$region")
            if (lang == "zh") {        // Android reports the script only sometimes; infer it from the region.
                add(if (region in setOf("TW", "HK", "MO")) "zh-Hant" else "zh-Hans")
            }
            add(lang)
            add("en")
        }
        for (key in candidates) this[key]?.takeIf { it.isNotBlank() }?.let { return it }
        return values.firstOrNull() ?: ""
    }

    private fun CourseDto.toProgram(): Program {
        val units = steps.flatMapIndexed { si, s -> s.units.map { u -> Triple(si, s, u) } }.mapIndexed { i, (_, s, u) ->
            Unit(i + 1, u.title.loc(), subtitle = s.title.loc(), minutes = ceil(u.seconds / 60.0).toInt().coerceAtLeast(1), body = u.content.loc(), eyebrow = u.kind.replaceFirstChar { it.uppercase() })
        }
        val minutes = steps.sumOf { s -> s.units.sumOf { it.seconds } } / 60
        return Program(id, title.loc(), ProgramKind.Course, units, sticker = STICKERS[id], cover = COVERS[id], caption = strings.stepsCaption(units.size, minutes), about = about.loc())
    }

    private fun RecoveryDto.toProgram() = Program(
        RECOVERY_ID, strings.recoveryName, ProgramKind.Daily,
        days.sortedBy { it.day }.map { d ->
            Unit(d.day, d.lesson.title.loc(), lede = d.lesson.focus.loc(), minutes = 5, eyebrow = "${strings.dayLabel(d.day)} · ${strings.levels[d.level] ?: d.level}",
                why = d.lesson.concept.loc(), example = d.lesson.example.loc(), takeaways = d.lesson.takeaways.loc(), mission = d.mission.title.loc() to d.mission.description.loc())
        },
        sticker = R.drawable.fig_rebuilding, caption = strings.recoveryCaption, about = strings.recoveryAbout, tagline = strings.recoveryTagline,
    )

    private fun ReadyDto.toProgram() = Program(
        READY_ID, strings.readyName, ProgramKind.Daily,
        days.sortedBy { it.day }.map { d ->
            Unit(d.day, d.title.loc(), minutes = d.minutes, eyebrow = "${strings.dayLabel(d.day)} · ${strings.minutesLabel(d.minutes)}", body = d.article.loc(),
                how = d.missions.map { it.title.loc() to null }, mission = strings.quest to d.quest.loc(), takeaways = d.success.loc())
        },
        sticker = R.drawable.fig_ready_when_you_are, caption = strings.readyCaption, about = strings.readyAbout, exploreOnly = true,
    )

    // Art: the prototype drew covers for four courses of its own list; three iOS courses (how_to_be_understood,
    // setting_boundaries, morning_routine) have no cover in the redesign style yet — asked from the designer
    // (docs/open-questions-for-team.md). Until then the four covers are spread so no screen shows the same one twice.
    /** One cover per course — no reuse. The last three arrived from the designer on 2026-10-07. */
    private val COVERS = mapOf("managing_stress" to R.drawable.cover_easing_stress, "sleeping_guide" to R.drawable.cover_better_sleep, "next_life_chapter" to R.drawable.cover_rebuilding,
        "how_to_be_understood" to R.drawable.cover_being_heard, "setting_boundaries" to R.drawable.cover_boundaries, "morning_routine" to R.drawable.cover_morning_reset)
    private val STICKERS = mapOf("managing_stress" to R.drawable.fig_breathe, "sleeping_guide" to R.drawable.fig_better_sleep, "next_life_chapter" to R.drawable.fig_rebuilding, "morning_routine" to R.drawable.fig_morning_reset, "how_to_be_understood" to R.drawable.fig_find_the_words, "setting_boundaries" to R.drawable.fig_no_contact)
}
private typealias L = Map<String, String>

/** App-owned copy for the catalog. English defaults keep unit tests Context-free. */
data class CatalogStrings(
    val recoveryName: String = "30-day action plan",
    val recoveryCaption: String = "30 days · one task a night",
    val recoveryAbout: String = "Thirty short lessons about what the pull toward your ex is made of, each with one small mission for the evening.",
    val recoveryTagline: String = "One 3–10 minute task each evening: phone away, one good thing, one reality check.",
    val readyName: String = "Ready When You Are",
    val readyCaption: String = "30 days · a short mission a day",
    val readyAbout: String = "For when dating is back on the table: thirty small missions about knowing what you want and saying it.",
    val quest: String = "Quest",
    val dayLabel: (Int) -> String = { "Day $it" },
    val minutesLabel: (Int) -> String = { "$it min" },
    val stepsCaption: (Int, Int) -> String = { steps, minutes -> "$steps steps · $minutes min" },
    val levels: Map<String, String> = mapOf("stabilize" to "Stabilise", "understandYourself" to "Understand yourself", "rebuildYourself" to "Rebuild yourself", "moveForward" to "Move forward"),
)
