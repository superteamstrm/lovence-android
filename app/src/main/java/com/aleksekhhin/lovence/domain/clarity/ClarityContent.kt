package com.aleksekhhin.lovence.domain.clarity

/** Screen kinds of a Clarity day (ported from iOS `ReconnectionCourseContent`, 2026-10-05). Days 1–4 and 14 keep their hand-built screens. */
sealed interface CScreen {
    data class Single(val question: String, val options: List<String>, val field: String) : CScreen
    data class Multi(val question: String, val subtitle: String?, val options: List<String>, val field: String, val min: Int = 1, val max: Int? = null) : CScreen
    data class Insight(val title: String, val paragraphs: List<String>) : CScreen
    data class Result(val kind: ResultKind) : CScreen
    data object MoodRing : CScreen
    data object MoodCompare : CScreen
    data class Timer(val seconds: Int, val title: String, val subtitle: String) : CScreen
    data object Commitments : CScreen
    data class DayComplete(val title: String, val body: String) : CScreen
}

enum class ResultKind { Day3, Day5Boundary, Day8Reciprocity, Day9Intentions, Day11Readiness, Day12Message, Day13Response, Day14Final }

data class ClarityDay(val index: Int, val title: String, val subtitle: String? = null, val minutes: Int, val screens: List<CScreen> = emptyList()) {
    /** Hand-built in `ClarityDayScreen` (prototype design); the generic flow renders the rest. */
    val isHandBuilt get() = screens.isEmpty()
}

/** iOS stores an option as its id: lowercase, spaces → underscores. Results match on these. */
fun optionId(title: String) = title.lowercase().replace(' ', '_')

object ClarityContent {
    val phases = listOf(1..4 to "Break the loop.", 5..9 to "See it clearly.", 10..14 to "Choose.")

    private val yesNoUnsure = listOf("Yes", "I'm not sure", "No")

    val days: List<ClarityDay> = listOf(
        ClarityDay(1, "Break the contact loop", "Why the urge to text feels so strong", 5),
        ClarityDay(2, "Face the real breakup", null, 6),
        ClarityDay(3, "Love or fear?", null, 5),
        ClarityDay(4, "Own your part", null, 6),
        ClarityDay(5, "Respect the boundary", null, 5, listOf(
            CScreen.Single("Has your ex asked you to give them space or stop contacting them?", listOf("Yes", "No", "I'm not sure"), "day5BoundaryRequest"),
            CScreen.Single("Are you currently blocked?", listOf("Yes", "No"), "day5Blocked"),
            CScreen.Single("Have they clearly told you the relationship is over?", listOf("Yes", "No", "It was unclear"), "day5RelationshipOver"),
            CScreen.Result(ResultKind.Day5Boundary),
            CScreen.Insight("Anxiety wants certainty.", listOf(
                "Rejection and uncertainty can activate rejection sensitivity, making an answer feel urgently necessary.",
                "Your brain may tell you: \"If I could just explain one more thing…\"",
                "But another message can't create mutual interest. A boundary isn't something you have to solve.")),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 5 complete", "Knowing where the boundary stands is the first step toward respecting it."),
        )),
        ClarityDay(6, "Make change real", null, 6, listOf(
            CScreen.Insight("\"I'll change\" isn't a plan.", listOf("Real change is specific.", "Instead of promising to become a completely different person, decide what you will actually do when the same situations happen again.")),
            CScreen.Commitments,
            CScreen.MoodRing,
            CScreen.DayComplete("Day 6 complete", "You've turned \"I'll change\" into something you could actually do differently."),
        )),
        ClarityDay(7, "Your first reality check", null, 5, listOf(
            CScreen.MoodCompare,
            CScreen.Single("Do you still want this specific relationship back?", yesNoUnsure, "day7StillWantsRelationship"),
            CScreen.Single("Could you accept \"no\" without trying to change their mind?", yesNoUnsure, "day7AcceptRejection"),
            CScreen.Insight("Distance isn't a trick to make someone miss you.", listOf(
                "No contact gives your emotional system time to settle so you can see the relationship more clearly.",
                "The goal isn't: \"How do I make them come back?\"", "It's: \"Can I make my next decision without panic?\"")),
            CScreen.DayComplete("Day 7 complete", "One week in — you're seeing what has actually changed, not just what you hope has."),
        )),
        ClarityDay(8, "Look for reciprocity", null, 5, listOf(
            CScreen.Multi("Since the breakup, have they…", null, listOf("Contacted me first", "Asked about my life", "Kept conversations going", "Suggested seeing me", "Responded warmly", "Responded briefly", "Ignored me", "Asked me not to contact them"), "day8ReciprocitySignals"),
            CScreen.Result(ResultKind.Day8Reciprocity),
            CScreen.Insight("Hope is a feeling. Reciprocity is behavior.", listOf(
                "This matters especially after a situationship, where uncertainty itself can make the connection feel unusually intense.",
                "Instead of asking: \"Do they secretly still love me?\"\nlook at: Who initiates? Who asks questions? Who makes plans? Who keeps the connection alive?",
                "Mutual interest eventually shows up in behavior.")),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 8 complete", "You're learning to read behavior instead of hoping your way to an answer."),
        )),
        ClarityDay(9, "Check your intentions", null, 5, listOf(
            CScreen.Single("Why do you want to reach out?", listOf("I want to reconnect", "I want to apologize", "I need closure", "I want to know if they miss me", "I want another chance", "They contacted me first"), "day9ContactReason"),
            CScreen.Single("What do you want them to feel after reading your message?", listOf("Safe to respond", "Curious", "Loved", "Guilty", "Afraid of losing me", "Understood"), "day9DesiredReaction"),
            CScreen.Single("Would you be okay if they read it and never replied?", yesNoUnsure, "day9AcceptNoReply"),
            CScreen.Result(ResultKind.Day9Intentions),
            CScreen.Insight("A message can look calm and still carry pressure.", listOf(
                "Pressure can appear through guilt, emotional bargaining or making someone responsible for how you feel.",
                "A safe reconnection attempt leaves room for one possibility: They may choose not to reconnect.")),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 9 complete", "Checking your intentions now means less regret about what you send later."),
        )),
        ClarityDay(10, "Survive the silence", null, 6, listOf(
            CScreen.Timer(90, "Don't do anything for 90 seconds.", "Let the discomfort be there without trying to fix it."),
            CScreen.Single("Where do you feel the discomfort most?", listOf("Chest", "Stomach", "Throat", "Everywhere", "I'm not sure"), "day10DiscomfortLocation"),
            CScreen.Multi("What could help you get through the urge without reaching out?", "Choose what you would actually do.", listOf("Put my phone away", "Go for a walk", "Listen to music", "Text a friend instead", "Write in Unsent Messages", "Use SOS", "Take a shower", "Go to sleep without checking again"), "day10CopingPlan", 1, 3),
            CScreen.Insight("Silence creates an information gap. And your brain hates information gaps.", listOf(
                "When someone emotionally important doesn't respond, uncertainty can trigger rumination — repeatedly checking, analysing and imagining explanations.",
                "Trying to get another response may calm that anxiety temporarily.", "Learning to tolerate not knowing gives you back control.")),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 10 complete", "You made it through the silence without needing another reply to feel okay."),
        )),
        ClarityDay(11, "Are you ready?", null, 5, listOf(
            CScreen.Single("Have they asked you not to contact them?", listOf("Yes", "No"), "day11RequestedNoContact"),
            CScreen.Single("Are you blocked?", listOf("Yes", "No"), "day11Blocked"),
            CScreen.Single("Could you accept no response?", yesNoUnsure, "day11AcceptNoResponse"),
            CScreen.Single("Could you accept a direct \"no\"?", yesNoUnsure, "day11AcceptDirectRejection"),
            CScreen.Single("Would you be able to stop after one message?", yesNoUnsure, "day11StopAfterOneMessage"),
            CScreen.Single("Are you reaching out to connect — or to stop your anxiety?", listOf("To connect", "Mostly to feel better", "I'm not sure"), "day11ReachingOutWhy"),
            CScreen.Result(ResultKind.Day11Readiness),
            CScreen.Insight("Being ready to reach out isn't about being fearless.", listOf("It means you can make contact without needing a particular response to feel okay.", "Reconnection requires two people who are both free to choose it.")),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 11 complete", "You now know, honestly, whether you're ready to reach out."),
        )),
        ClarityDay(12, "One message. That's it.", "Only if days 1–11 still say yes", 5, listOf(
            CScreen.Result(ResultKind.Day12Message),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 12 complete", "Whatever path this day took, your part in it is done."),
        )),
        ClarityDay(13, "Don't chase the answer", null, 5, listOf(
            CScreen.Single("What happened?", listOf("They replied warmly", "They replied neutrally", "They replied coldly", "They said they don't want contact", "They haven't replied"), "day13ResponseType"),
            CScreen.Result(ResultKind.Day13Response),
            CScreen.Insight("Your brain will want to turn clues into answers.", listOf(
                "After a breakup — especially after an uncertain situationship — small signals can feel much bigger than they actually are.",
                "Why did they take so long? Why did they use that emoji? Why didn't they ask me anything?",
                "This is your brain trying to resolve uncertainty. Look for patterns, not clues.")),
            CScreen.MoodRing,
            CScreen.DayComplete("Day 13 complete", "You read the situation instead of chasing a clearer answer."),
        )),
        ClarityDay(14, "Choose what happens next", null, 7),
    )

    fun day(index: Int) = days.firstOrNull { it.index == index }
}
