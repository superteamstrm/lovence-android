package com.aleksekhhin.lovence.data

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/** Event names are the wire format Firebase ingests: lowercase snake_case, under 40 chars. */
@Suppress("EnumEntryName")
enum class Event { onboarding_flow_shown, onboarding_finished, paywall_shown, paywall_closed, purchase_success, onboarding_question_answered, onboarding_result_view, onboarding_result_action, goal_changed, portrait_completed, portrait_paywall_shown, portrait_sketch_drawn, portrait_sketch_failed, portrait_sketch_retry, portrait_saved, portrait_shared, web_funnel_linked, web_funnel_identified, web_funnel_cancel_opened, web2app_open }

/**
 * A second analytics destination alongside Firebase, kept behind an interface so the SDK itself
 * stays in its own file (`sdk/AmplitudeInit`) and this one keeps importing only Firebase.
 */
interface AnalyticsSink {
    fun track(name: String, props: Map<String, Any?>)
    fun setUserId(id: String?)
    fun setUserProperties(props: Map<String, Any?>)
}

/**
 * The one door to analytics. Every event goes to Firebase and to Amplitude — fanning out here
 * rather than at the call sites is what makes "is this user visible in Amplitude" a question with
 * a single answer, instead of one per screen.
 */
class AnalyticsRepository(private val firebase: FirebaseAnalytics, private val sink: AnalyticsSink) {
    fun logEvent(event: Event, props: Map<String, Any?> = emptyMap()) {
        val b = Bundle()
        props.forEach { (k, v) -> when (v) { null -> Unit; is String -> b.putString(k, v); is Int -> b.putInt(k, v); is Long -> b.putLong(k, v); is Boolean -> b.putBoolean(k, v); else -> b.putString(k, v.toString()) } }
        firebase.logEvent(event.name, b)
        sink.track(event.name, props)
    }

    /**
     * The identity both destinations are keyed by. For a web2app buyer this is the FunnelFox
     * `user_id` from the deeplink — the same string the Adapty profile is identified with — so a
     * person can be followed from the funnel through to the app without a join table.
     */
    fun setUserId(id: String?) {
        firebase.setUserId(id)
        sink.setUserId(id)
    }

    /** Amplitude only: Firebase user properties are a separate, capped namespace we do not need here. */
    fun setUserProperties(props: Map<String, Any?>) = sink.setUserProperties(props)

    fun fetchAppInstanceId(onResult: (String?) -> Unit) { firebase.appInstanceId.addOnSuccessListener(onResult).addOnFailureListener { onResult(null) } }
}
