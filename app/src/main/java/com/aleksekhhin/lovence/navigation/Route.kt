package com.aleksekhhin.lovence.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    /** 00a Splash: the launch screen that waits for whatever the first real screen needs. */
    @Serializable data object Splash : Route
    @Serializable data object Welcome : Route
    @Serializable data object SignIn : Route
    @Serializable data object Shell : Route
    /** An Adapty Flow Builder flow; `placement` is a [com.aleksekhhin.lovence.domain.adapty.Placement] name. */
    @Serializable data class Flow(val placement: String, val afterOnboarding: Boolean = false) : Route
    /** The native onboarding (`onboardingType = default`). */
    @Serializable data object Onboarding : Route
    /** Q3 again, from Profile / Explore "change goal". */
    @Serializable data object GoalEdit : Route
    /** Nested SOS graph root; every entry starts on Pause. */
    @Serializable data object Sos : Route
    @Serializable data object Safety : Route
    @Serializable data object NoContact : Route
    @Serializable data object NoContactSetup : Route
    @Serializable data object Breathe : Route
    @Serializable data object Roadmap : Route
    @Serializable data object Milestones : Route
    @Serializable data class MilestoneReached(val tier: Int) : Route
    @Serializable data object Programs : Route
    @Serializable data class ProgramDay(val id: String) : Route
    @Serializable data class Course(val id: String) : Route
    @Serializable data class CoursesList(val kind: String) : Route
    @Serializable data class Lesson(val id: String) : Route
    @Serializable data object ThoughtJournal : Route
    @Serializable data object JournalEntry : Route
    @Serializable data object Patterns : Route
    @Serializable data object Notifications : Route
    @Serializable data object MyData : Route
    @Serializable data object Settings : Route
    @Serializable data object ClaritySafety : Route
    @Serializable data object ClarityQuiz : Route
    @Serializable data class ClarityResult(val kind: String) : Route
    @Serializable data object ClarityPlan : Route
    @Serializable data class ClarityDay(val day: Int) : Route
    /** Second-wave features (Find the words, Portrait, Love Palm) — one "coming later" screen for now. */
    @Serializable data class ComingLater(val titleKey: String) : Route
    @Serializable data object LovePalm : Route
    @Serializable data object Portrait : Route
    @Serializable data object FindWords : Route
    @Serializable data object FindWordsHistory : Route
}

sealed interface SosRoute {
    @Serializable data object Pause : SosRoute
    @Serializable data object Options : SosRoute
    @Serializable data object Vault : SosRoute
    @Serializable data class Kept(val fromReasons: Boolean) : SosRoute
    @Serializable data object Letters : SosRoute
    @Serializable data object Simulator : SosRoute
    @Serializable data object Reasons : SosRoute
}

sealed interface ShellRoute {
    @Serializable data object Home : ShellRoute
    @Serializable data object Explore : ShellRoute
    @Serializable data object Profile : ShellRoute
}
