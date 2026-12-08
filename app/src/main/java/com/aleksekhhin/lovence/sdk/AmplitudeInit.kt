package com.aleksekhhin.lovence.sdk

import android.app.Application
import com.aleksekhhin.lovence.BuildConfig
import com.aleksekhhin.lovence.data.AnalyticsSink
import com.amplitude.android.Amplitude
import com.amplitude.android.Configuration
import com.amplitude.android.DefaultTrackingOptions
import com.amplitude.common.Logger

/**
 * Amplitude (project `lovenceandroid`). The only file that imports `com.amplitude`.
 *
 * It exists for one reason: web2app buyers were not showing up (LOVAN-24). The usual cause is not
 * the identity but the silence — a buyer who comes off the funnel skips Welcome, the onboarding and
 * the paywall, so every event this app sends by hand is an event they never reach, and the profile
 * looks empty. [DefaultTrackingOptions] fixes that on its own: sessions, app opens and screen views
 * are recorded whether or not the person ever touches an instrumented screen.
 *
 * The identity is set elsewhere — `AnalyticsRepository.setUserId`, from the one place that knows
 * who the user is (see `WebFunnelRepository`).
 */
class AmplitudeInit(private val apiKey: String = BuildConfig.AMPLITUDE_API_KEY) : AnalyticsSink {
    private var amplitude: Amplitude? = null

    fun initialize(app: Application) {
        amplitude = Amplitude(
            Configuration(
                apiKey = apiKey,
                context = app,
                defaultTracking = DefaultTrackingOptions(sessions = true, appLifecycles = true, screenViews = true),
            ),
        ).also {
            // Debug only: without it the SDK is silent, and "did that event actually leave the
            // device" is unanswerable from a log. Amplitude's own storage lives under a directory
            // whose name contains `$`, which no adb shell will read back for you.
            if (BuildConfig.DEBUG) it.logger.logMode = Logger.LogMode.DEBUG
        }
    }

    override fun track(name: String, props: Map<String, Any?>) {
        amplitude?.track(name, props.filterValues { it != null })
    }

    /**
     * `null` logs the user out of this identity — the next events are attributed to the device
     * alone. Called that way nowhere today; kept because the SDK's own contract reads that way.
     */
    override fun setUserId(id: String?) {
        amplitude?.setUserId(id)
    }

    override fun setUserProperties(props: Map<String, Any?>) {
        val values = props.filterValues { it != null }
        if (values.isEmpty()) return
        val identify = com.amplitude.core.events.Identify()
        values.forEach { (key, value) -> identify.set(key, value.toString()) }
        amplitude?.identify(identify)
    }
}
