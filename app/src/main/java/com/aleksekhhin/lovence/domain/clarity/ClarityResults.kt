package com.aleksekhhin.lovence.domain.clarity

data class ResultContent(val title: String, val paragraphs: List<String>, val cta: String = "Continue")

/** Pure port of iOS `ReconnectionResultEngine`: answers (field → option ids) in, copy out. */
object ClarityResults {
    private fun Map<String, List<String>>.one(field: String) = this[field]?.firstOrNull()
    private fun Map<String, List<String>>.set(field: String) = this[field].orEmpty().toSet()

    fun contactAllowed(a: Map<String, List<String>>) = !(a.one("day5BoundaryRequest") == "yes" || a.one("day5Blocked") == "yes")

    fun reconnectionReady(a: Map<String, List<String>>) = !(a.one("day11RequestedNoContact") == "yes" || a.one("day11Blocked") == "yes" ||
        a.one("day11AcceptNoResponse") == "no" || a.one("day11AcceptDirectRejection") == "no" || a.one("day11StopAfterOneMessage") == "no")

    fun day3Type(a: Map<String, List<String>>): String {
        val s = a.set("day3ReconnectionReasons")
        val love = s.intersect(setOf("i_genuinely_love_them", "we_were_good_together", "i_believe_things_could_be_different")).size
        val fear = s.intersect(setOf("i'm_afraid_of_losing_them", "i_don't_want_them_with_someone_else", "i'm_scared_of_being_alone", "i_miss_how_they_made_me_feel")).size
        return when { fear > love -> "fear_of_loss"; love > fear -> "emotional_attachment"; else -> "mixed" }
    }

    fun day8Type(a: Map<String, List<String>>): String {
        val s = a.set("day8ReciprocitySignals")
        if (s.any { it in setOf("ignored_me", "asked_me_not_to_contact_them") }) return "low"
        return if (s.intersect(setOf("contacted_me_first", "asked_about_my_life", "kept_conversations_going", "suggested_seeing_me", "responded_warmly")).size >= 3) "strong" else "mixed"
    }

    fun content(kind: ResultKind, a: Map<String, List<String>>): ResultContent = when (kind) {
        ResultKind.Day3 -> when (day3Type(a)) {
            "fear_of_loss" -> ResultContent("Fear of Loss", listOf("What's pulling you back looks less like love for who they are, and more like fear of what letting go would mean — being alone, starting over, or losing the future you imagined."))
            "emotional_attachment" -> ResultContent("Emotional Attachment", listOf("There's real love and connection in why you want this back — but attachment can grow strongest right when it's threatened, so it's worth checking whether the relationship itself, not just the bond, was working."))
            else -> ResultContent("Love & Fear Are Mixed", listOf("Both are pulling at you about equally right now — genuine love for them, and fear of what losing them would mean. Untangling the two is what the next few days are for."))
        }
        ResultKind.Day5Boundary -> if (!contactAllowed(a)) ResultContent("Their boundary is clear.", listOf("Reaching out again wouldn't create reconnection. Right now, the respectful next step is to give them space."))
            else ResultContent("There's no explicit no-contact boundary.", listOf("That doesn't mean you need to reach out yet. You still have time to decide whether contact would be healthy for both of you."))
        ResultKind.Day8Reciprocity -> when (day8Type(a)) {
            "strong" -> ResultContent("Strong Signs of Reciprocity", listOf("They're showing up in behavior, not just words — initiating, asking, engaging."))
            "low" -> ResultContent("Little Reciprocity Right Now", listOf("What you're seeing right now doesn't look like mutual interest — that's information, not a verdict on you."))
            else -> ResultContent("Mixed Signals", listOf("There's some engagement, but it's not consistent enough yet to read as clear reciprocity."))
        }
        ResultKind.Day9Intentions -> {
            val reaction = a.one("day9DesiredReaction"); val noReply = a.one("day9AcceptNoReply")
            when {
                reaction in setOf("guilty", "afraid_of_losing_me") || noReply == "no" -> ResultContent("You may be hoping the message changes their decision.", listOf("That's worth noticing before you write anything — a message meant to change someone's mind rarely reads as safe to them."))
                reaction in setOf("safe_to_respond", "curious", "understood") && noReply == "yes" -> ResultContent("You're looking for connection.", listOf("That's a healthier place to reach out from than most."))
                else -> ResultContent("You may still be looking for reassurance.", listOf("That's normal after a breakup — just be honest with yourself about what you actually need right now."))
            }
        }
        ResultKind.Day11Readiness -> if (reconnectionReady(a)) ResultContent("You may be ready for one respectful attempt.", listOf("Being ready doesn't mean being fearless — it means you can reach out without needing a specific response to feel okay."))
            else ResultContent("You're not ready to reach out yet.", listOf(if (a.one("day11RequestedNoContact") == "yes" || a.one("day11Blocked") == "yes") "They've asked for space, or you're blocked — that's a clear signal, not something to work around." else "Silence still feels like something you would need to fix."))
        ResultKind.Day12Message -> if (!contactAllowed(a) || !reconnectionReady(a)) ResultContent("Not Sending Is Also a Choice", listOf(
                if (!contactAllowed(a)) "Right now, there's a clear signal that contact isn't welcome. Sending a message wouldn't be reconnection — it would override a boundary they already set."
                else "You're not fully ready for whatever answer comes back. Sending a message before that readiness is there usually creates more anxiety, not more clarity.",
                "Waiting for the right moment isn't avoidance. A message sent to relieve your own anxiety rarely reads as calm to the other person."))
            else ResultContent("One Message. That's It.", listOf(
                "Send one message. Don't call immediately afterward. Don't send another explanation. Don't ask why they haven't replied. Give them space to decide.",
                when (a.one("day9ContactReason")) {
                    "i_want_to_apologize" -> "Hi, [Name]. I've thought about what happened, and I understand that I hurt you. I don't expect a response and I don't want to pressure you. I just wanted to sincerely apologize and take responsibility for my part."
                    "they_contacted_me_first" -> "Hi. Thanks for reaching out. It's good to hear from you. I've had some time to think too, and I'd be open to talking calmly without pressure or rushing anything."
                    else -> "Hi, [Name]. I've taken some time to think about what happened and my part in it. I don't want to pressure you or change your mind. If you'd ever be open to talking, I'd be open to that too. If not, I understand and I'll respect it."
                },
                "Sending the message means giving up control of what happens next. Your part ends when the message is sent."))
        ResultKind.Day13Response -> when (a.one("day13ResponseType")) {
            "they_replied_warmly" -> ResultContent("They're engaging with the connection.", listOf("Don't rush into discussing the relationship immediately."))
            "they_replied_neutrally" -> ResultContent("They responded, but their intentions are still unclear.", listOf("Match their pace instead of trying to create more closeness."))
            "they_replied_coldly" -> ResultContent("Their response suggests they need more distance.", listOf("Don't try to turn a cold response into a warm one."))
            "they_said_they_don't_want_contact" -> ResultContent("They've given you a clear answer.", listOf("Respecting it is the next step."))
            else -> ResultContent("Silence is information too.", listOf("Don't send another message to force clarity."))
        }
        ResultKind.Day14Final -> when (a.one("day13ResponseType")) {
            "they_replied_warmly" -> ResultContent("Take It Slowly", listOf("There are signs of mutual interest. Don't rush back into the old relationship. Let both of you show through actions whether something healthier can grow."), "Continue Carefully")
            "they_replied_neutrally" -> ResultContent("Let Their Actions Create Clarity", listOf("The connection is still uncertain. Match their pace and don't push for an immediate relationship conversation."), "Give It Time")
            "they_replied_coldly" -> ResultContent("Create Space", listOf("Their response is telling you they're not moving toward reconnection right now. You don't need to persuade them."), "Step Back")
            "they_said_they_don't_want_contact" -> ResultContent("Respect the Answer", listOf("You received clarity, even if it wasn't the answer you hoped for. Don't initiate contact again."), "Move Forward")
            else -> ResultContent("Don't Send Message #2", listOf("No response is information too. Return to the plan you created on Day 10 instead of trying to get another answer."), "Use My Plan")
        }
    }
}
