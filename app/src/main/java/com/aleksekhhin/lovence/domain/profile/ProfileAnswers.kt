package com.aleksekhhin.lovence.domain.profile

import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Roadmap stages as verbs (prototype Roadmap.html; iOS `RDStageKind`). */
enum class Stage(val nameRes: Int, val pathRes: Int, val lineRes: Int) {
    Feel(R.string.stage_feel, R.string.stage_feel_sub, R.string.stage_feel_line),
    Understand(R.string.stage_understand, R.string.stage_understand_sub, R.string.stage_understand_line),
    Rebuild(R.string.stage_rebuild, R.string.stage_rebuild_sub, R.string.stage_rebuild_line),
    Grow(R.string.stage_grow, R.string.stage_grow_sub, R.string.stage_grow_line),
    Open(R.string.stage_open, R.string.stage_open_sub, R.string.stage_open_line),
}

/** Q3, the declared goal (R-00): decides what the app shows and what it hides. */
enum class Goal(val titleRes: Int, val detailRes: Int, val shortRes: Int) {
    distance(R.string.goal_distance_title, R.string.goal_distance_detail, R.string.goal_distance),
    clarity(R.string.goal_clarity_title, R.string.goal_clarity_detail, R.string.goal_clarity),
    unsure(R.string.goal_unsure_title, R.string.goal_unsure_detail, R.string.goal_unsure),
}

/** Q1 → where the stage starts (iOS `RDFeelingNow.stage`). */
enum class FeelingNow(val titleRes: Int, val stage: Stage) {
    cantAccept(R.string.ob_feeling_cant_accept, Stage.Feel), missThem(R.string.ob_feeling_miss_them, Stage.Feel), movingOn(R.string.ob_feeling_moving_on, Stage.Understand),
    littleBetter(R.string.ob_feeling_better, Stage.Rebuild), newChapter(R.string.ob_feeling_new_chapter, Stage.Grow),
}
/** Q2, multi. */
enum class HardEvening(val titleRes: Int, val observationRes: Int) {
    wantToText(R.string.ob_loop_text, R.string.ob_obs_text), checkProfile(R.string.ob_loop_profile, R.string.ob_obs_profile), replay(R.string.ob_loop_replay, R.string.ob_obs_replay),
    blameMyself(R.string.ob_loop_blame, R.string.ob_obs_blame), everythingHurts(R.string.ob_loop_hurts, R.string.ob_obs_hurts),
}
/** Q4. */
enum class TimeSince(val titleRes: Int) { days(R.string.ob_time_days), weeks(R.string.ob_time_weeks), months(R.string.ob_time_months), longer(R.string.ob_time_longer) }
/** Q6. */
enum class HardestTime(val titleRes: Int, val observationRes: Int) {
    lateNight(R.string.ob_hardest_night, R.string.ob_obs_night), mornings(R.string.ob_hardest_mornings, R.string.ob_obs_mornings),
    weekends(R.string.ob_hardest_weekends, R.string.ob_obs_weekends), whenTheyPost(R.string.ob_hardest_post, R.string.ob_obs_post),
}

/** The six answers, stored on the device (iOS `RDProfileAnswers`). `contactRule` = No Contact rule indices (0 messages, 1 calls, 2 meetings, 3 reactions, 4 profile). */
@Serializable
data class ProfileAnswers(
    val feeling: FeelingNow? = null,
    val hardEvenings: List<HardEvening> = emptyList(),
    val goal: Goal? = null,
    val timeSince: TimeSince? = null,
    val contactRule: List<Int> = listOf(0, 1, 2),
    val hardestTime: HardestTime? = null,
    val completedAt: Long? = null,
) {
    val stage: Stage get() = feeling?.stage ?: Stage.Feel
    val isComplete get() = completedAt != null
    /** Clarity plan is for the clarity goal only (R-00); the caller adds "or already started". */
    val showsClarity get() = goal == Goal.clarity
}

/** The result screen's content (iOS `RDOnboardingResult`): three observations and exactly one task for tonight. */
data class OnboardingResult(val stage: Stage, val observations: List<Int>, val taskRes: Int, val taskMinutes: Int) {
    companion object {
        fun from(a: ProfileAnswers): OnboardingResult {
            val obs = buildList {
                a.hardestTime?.let { add(it.observationRes) }
                HardEvening.entries.firstOrNull { it in a.hardEvenings }?.let { add(it.observationRes) }
                add(when (a.stage) { Stage.Feel -> R.string.ob_obs_stage_feel; Stage.Understand -> R.string.ob_obs_stage_understand; Stage.Rebuild -> R.string.ob_obs_stage_rebuild; else -> R.string.ob_obs_stage_grow })
            }
            val reaches = HardEvening.wantToText in a.hardEvenings || HardEvening.checkProfile in a.hardEvenings
            val replays = HardEvening.replay in a.hardEvenings || HardEvening.blameMyself in a.hardEvenings
            val (task, min) = when { reaches -> R.string.ob_task_phone to 3; replays -> R.string.ob_task_write to 3; else -> R.string.ob_task_breathe to 1 }
            return OnboardingResult(a.stage, obs, task, min)
        }
    }
}

interface ProfileRepository {
    val answers: StateFlow<ProfileAnswers>
    fun save(a: ProfileAnswers)
    fun setGoal(goal: Goal)
}

class ProfileRepositoryImpl(private val prefs: PreferencesRepository) : ProfileRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private val _answers = MutableStateFlow(prefs.profileJson()?.let { runCatching { json.decodeFromString<ProfileAnswers>(it) }.getOrNull() } ?: ProfileAnswers())
    override val answers = _answers.asStateFlow()
    override fun save(a: ProfileAnswers) { _answers.update { a }; prefs.setProfileJson(json.encodeToString(a)); prefs.setContactRule(a.contactRule.toSet()) }
    override fun setGoal(goal: Goal) = save(_answers.value.copy(goal = goal))
}
