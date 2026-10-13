package com.aleksekhhin.lovence.data

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/** Event names are the wire format Firebase ingests: lowercase snake_case, under 40 chars. */
@Suppress("EnumEntryName")
enum class Event { onboarding_flow_shown, onboarding_finished, paywall_shown, paywall_closed, purchase_success, onboarding_question_answered, onboarding_result_view, onboarding_result_action, goal_changed, portrait_completed, portrait_unlock, sign_in_finished }

/** The only file that imports Firebase Analytics. */
class AnalyticsRepository(private val firebase: FirebaseAnalytics) {
    fun logEvent(event: Event, props: Map<String, Any?> = emptyMap()) {
        val b = Bundle()
        props.forEach { (k, v) -> when (v) { null -> Unit; is String -> b.putString(k, v); is Int -> b.putInt(k, v); is Long -> b.putLong(k, v); is Boolean -> b.putBoolean(k, v); else -> b.putString(k, v.toString()) } }
        firebase.logEvent(event.name, b)
    }
    fun setUserId(id: String?) = firebase.setUserId(id)
    fun fetchAppInstanceId(onResult: (String?) -> Unit) { firebase.appInstanceId.addOnSuccessListener(onResult).addOnFailureListener { onResult(null) } }
}
