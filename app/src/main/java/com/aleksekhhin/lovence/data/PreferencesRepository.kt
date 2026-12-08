package com.aleksekhhin.lovence.data

import android.content.SharedPreferences
import androidx.core.content.edit

data class Draft(val text: String, val savedAt: Long)

/** The one typed door to SharedPreferences. Reactive state lives in domain StateFlows, not here. */
interface PreferencesRepository {
    fun hasSeenWelcome(): Boolean
    fun hasFinishedOnboarding(): Boolean
    fun setHasFinishedOnboarding(value: Boolean)
    /** Per-install id for Adapty's customerUserId. Persisted once, then never recomputed. */
    fun getOrCreateStableUserId(androidId: String?): String
    /** web2app identity from the FunnelFox OneLink; `null` for an ordinary install. */
    fun webFunnelUserId(): String?
    fun webFunnelEmail(): String?
    fun setWebFunnelIdentity(userId: String, email: String?)
    /** Delete Account: the web2app identity goes, unlike on "delete my data" ([clearAll] keeps it). */
    fun clearWebFunnelIdentity()
    /** The funnel id an account deletion erased, so the install's replayed conversion data cannot bring it back. */
    fun deletedWebFunnelUserId(): String?
    fun setDeletedWebFunnelUserId(id: String?)
    fun setHasSeenWelcome(value: Boolean)
    /** Set on first read; Part 1 uses it as the "days of no contact" origin. */
    fun firstLaunchAt(): Long
    fun unsentDraft(): Draft?
    fun setUnsentDraft(draft: Draft?)
    /** Epoch day the no-contact count starts from; null = not set up yet. */
    fun noContactStartDay(): Long?
    fun setNoContactStartDay(day: Long?)
    /** Indices into the contact-rule list (Messages, Calls, Meeting up, Reacting, Checking profile). */
    fun contactRule(): Set<Int>
    fun setContactRule(rule: Set<Int>)
    /** Today's mood check-in: epoch day + mood name, null if none today. */
    fun moodToday(today: Long): String?
    fun setMoodToday(today: Long, mood: String?)
    fun notificationFlag(key: String, default: Boolean): Boolean
    fun setNotificationFlag(key: String, value: Boolean)
    /** Epoch day the daily-cap push was last sent, or -1. */
    /** Quiet hours, 0–23; default 22 → 8 (prototype). */
    fun quietFrom(): Int
    fun quietUntil(): Int
    fun setQuietHours(from: Int, until: Int)
    fun nudgeDay(): Long
    fun setNudgeDay(epochDay: Long)
    fun clarityDay1Line(): Pair<String, Long>?
    fun setClarityDay1Line(text: String)
    /** Course ids bookmarked for later (iOS FavoritesStore). */
    fun savedCourses(): Set<String>
    fun toggleSavedCourse(id: String): Boolean
    /** The whole Clarity plan state as one JSON blob (see domain/clarity/ClarityProgress). */
    fun profileJson(): String?
    fun setProfileJson(value: String)
    fun clarityJson(): String?
    fun setClarityJson(value: String)
    fun clearAll()
}

class PreferencesRepositoryImpl(
    private val prefs: SharedPreferences,
    private val now: () -> Long = System::currentTimeMillis,
) : PreferencesRepository {
    override fun hasSeenWelcome() = prefs.getBoolean(Keys.HAS_SEEN_WELCOME, false)
    override fun hasFinishedOnboarding() = prefs.getBoolean(Keys.ONBOARDING_DONE, false)
    override fun setHasFinishedOnboarding(value: Boolean) = prefs.edit { putBoolean(Keys.ONBOARDING_DONE, value) }
    override fun getOrCreateStableUserId(androidId: String?): String {
        prefs.getString(Keys.STABLE_USER_ID, null)?.let { return it }
        val candidate = androidId?.takeIf { it.isNotBlank() && it != Keys.BUGGY_ANDROID_ID } ?: java.util.UUID.randomUUID().toString()
        prefs.edit { putString(Keys.STABLE_USER_ID, candidate) }
        return candidate
    }
    override fun setHasSeenWelcome(value: Boolean) = prefs.edit { putBoolean(Keys.HAS_SEEN_WELCOME, value) }
    override fun webFunnelUserId(): String? = prefs.getString(Keys.WEB_FUNNEL_USER_ID, null)?.takeIf { it.isNotBlank() }
    override fun webFunnelEmail(): String? = prefs.getString(Keys.WEB_FUNNEL_EMAIL, null)?.takeIf { it.isNotBlank() }
    override fun setWebFunnelIdentity(userId: String, email: String?) = prefs.edit {
        putString(Keys.WEB_FUNNEL_USER_ID, userId)
        if (email == null) remove(Keys.WEB_FUNNEL_EMAIL) else putString(Keys.WEB_FUNNEL_EMAIL, email)
    }
    /**
     * `commit`, not `apply`, here and for the marker below: an account deletion that is still
     * sitting in the write queue when the process dies has not happened, and the buyer comes back
     * on the next launch. Both run off the main thread (`DataActions.deleteAccount`).
     */
    override fun clearWebFunnelIdentity() { prefs.edit(commit = true) { remove(Keys.WEB_FUNNEL_USER_ID); remove(Keys.WEB_FUNNEL_EMAIL) } }
    override fun deletedWebFunnelUserId(): String? = prefs.getString(Keys.WEB_FUNNEL_DELETED_USER_ID, null)?.takeIf { it.isNotBlank() }
    override fun setDeletedWebFunnelUserId(id: String?) {
        prefs.edit(commit = id != null) {
            if (id == null) remove(Keys.WEB_FUNNEL_DELETED_USER_ID) else putString(Keys.WEB_FUNNEL_DELETED_USER_ID, id)
        }
    }

    override fun firstLaunchAt(): Long {
        val v = prefs.getLong(Keys.FIRST_LAUNCH_AT, 0L)
        if (v != 0L) return v
        return now().also { prefs.edit { putLong(Keys.FIRST_LAUNCH_AT, it) } }
    }

    override fun unsentDraft(): Draft? {
        val text = prefs.getString(Keys.DRAFT_TEXT, null)?.takeIf { it.isNotBlank() } ?: return null
        return Draft(text, prefs.getLong(Keys.DRAFT_AT, 0L))
    }

    override fun setUnsentDraft(draft: Draft?) = prefs.edit {
        if (draft == null || draft.text.isBlank()) { remove(Keys.DRAFT_TEXT); remove(Keys.DRAFT_AT) }
        else { putString(Keys.DRAFT_TEXT, draft.text); putLong(Keys.DRAFT_AT, draft.savedAt) }
    }

    override fun noContactStartDay(): Long? = prefs.getLong(Keys.NC_START, -1L).takeIf { it >= 0 }
    override fun setNoContactStartDay(day: Long?) = prefs.edit { if (day == null) remove(Keys.NC_START) else putLong(Keys.NC_START, day) }
    override fun savedCourses(): Set<String> = prefs.getStringSet(Keys.SAVED_COURSES, null) ?: emptySet()
    override fun toggleSavedCourse(id: String): Boolean {
        val next = savedCourses().let { if (id in it) it - id else it + id }
        prefs.edit { putStringSet(Keys.SAVED_COURSES, next) }
        return id in next
    }
    override fun contactRule(): Set<Int> = prefs.getStringSet(Keys.NC_RULE, null)?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(0, 1, 2)
    override fun setContactRule(rule: Set<Int>) = prefs.edit { putStringSet(Keys.NC_RULE, rule.map { it.toString() }.toSet()) }
    override fun moodToday(today: Long): String? = if (prefs.getLong(Keys.MOOD_DAY, -1L) == today) prefs.getString(Keys.MOOD, null) else null
    override fun setMoodToday(today: Long, mood: String?) = prefs.edit { if (mood == null) { remove(Keys.MOOD); remove(Keys.MOOD_DAY) } else { putString(Keys.MOOD, mood); putLong(Keys.MOOD_DAY, today) } }
    override fun notificationFlag(key: String, default: Boolean) = prefs.getBoolean("ntf_$key", default)
    override fun setNotificationFlag(key: String, value: Boolean) = prefs.edit { putBoolean("ntf_$key", value) }
    override fun quietFrom() = prefs.getInt("ntf_quiet_from", 22)
    override fun quietUntil() = prefs.getInt("ntf_quiet_until", 8)
    override fun setQuietHours(from: Int, until: Int) = prefs.edit { putInt("ntf_quiet_from", from); putInt("ntf_quiet_until", until) }
    override fun nudgeDay() = prefs.getLong("ntf_day", -1)
    override fun setNudgeDay(epochDay: Long) = prefs.edit { putLong("ntf_day", epochDay) }
    override fun clarityDay1Line(): Pair<String, Long>? = prefs.getString(Keys.CL_DAY1, null)?.let { it to prefs.getLong(Keys.CL_DAY1_AT, 0L) }
    override fun setClarityDay1Line(text: String) = prefs.edit { putString(Keys.CL_DAY1, text); putLong(Keys.CL_DAY1_AT, now()) }
    override fun profileJson(): String? = prefs.getString(Keys.PROFILE, null)
    override fun setProfileJson(value: String) = prefs.edit { putString(Keys.PROFILE, value) }
    override fun clarityJson(): String? = prefs.getString(Keys.CLARITY, null)
    override fun setClarityJson(value: String) = prefs.edit { putString(Keys.CLARITY, value) }
    /**
     * Everything but the identities a purchase is recognised by: the Adapty customerUserId, and
     * the web2app identity from the FunnelFox link — a plan bought on the website must survive
     * "delete my data" exactly as a Play purchase does. Delete Account is the one that unlinks the
     * buyer; it clears the identity itself first and leaves the id it erased, which is kept here
     * too so the install's replayed conversion data cannot link it again.
     */
    override fun clearAll() {
        val id = prefs.getString(Keys.STABLE_USER_ID, null)
        val webUser = prefs.getString(Keys.WEB_FUNNEL_USER_ID, null)
        val webEmail = prefs.getString(Keys.WEB_FUNNEL_EMAIL, null)
        val webDeleted = prefs.getString(Keys.WEB_FUNNEL_DELETED_USER_ID, null)
        prefs.edit {
            clear()
            if (id != null) putString(Keys.STABLE_USER_ID, id)
            if (webUser != null) putString(Keys.WEB_FUNNEL_USER_ID, webUser)
            if (webEmail != null) putString(Keys.WEB_FUNNEL_EMAIL, webEmail)
            if (webDeleted != null) putString(Keys.WEB_FUNNEL_DELETED_USER_ID, webDeleted)
        }
    }

    private object Keys {
        const val ONBOARDING_DONE = "onboarding_done"
        const val CLARITY = "clarity_state"
        const val PROFILE = "profile_answers"
        const val STABLE_USER_ID = "stable_user_id"
        const val WEB_FUNNEL_USER_ID = "web_funnel_user_id"
        const val WEB_FUNNEL_EMAIL = "web_funnel_email"
        const val WEB_FUNNEL_DELETED_USER_ID = "web_funnel_deleted_user_id"
        const val BUGGY_ANDROID_ID = "9774d56d682e549c"   // shared by many old devices
        const val CL_DAY1 = "clarity_day1_line"
        const val SAVED_COURSES = "saved_courses"
        const val CL_DAY1_AT = "clarity_day1_at"
        const val NC_START = "nocontact_start_day"
        const val NC_RULE = "nocontact_rule"
        const val MOOD = "mood_today"
        const val MOOD_DAY = "mood_today_day"
        const val HAS_SEEN_WELCOME = "has_seen_welcome"
        const val FIRST_LAUNCH_AT = "first_launch_at"
        const val DRAFT_TEXT = "unsent_draft_text"
        const val DRAFT_AT = "unsent_draft_at"
    }
}
