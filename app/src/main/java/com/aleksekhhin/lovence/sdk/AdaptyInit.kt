package com.aleksekhhin.lovence.sdk

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.provider.Settings
import com.adapty.Adapty
import com.adapty.models.AdaptyConfig
import com.adapty.utils.AdaptyLogLevel
import com.aleksekhhin.lovence.BuildConfig
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.adapty.AdaptyClient

/**
 * Boots Adapty. The customerUserId is bound at activation (never via a later identify()) so a
 * reinstall's replayed purchase lands on the same Adapty customer. One of the two files that
 * may import com.adapty.* besides the flow screen wrapper.
 */
class AdaptyInit(private val context: Context, private val prefs: PreferencesRepository, private val analytics: AnalyticsRepository, private val client: AdaptyClient) {
    /** The id Adapty was activated with; AppsFlyer and Analytics get the same one. */
    @SuppressLint("HardwareIds")
    fun initialize(app: Application): String {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        val customerUserId = prefs.getOrCreateStableUserId(androidId)
        Adapty.logLevel = if (BuildConfig.DEBUG) AdaptyLogLevel.VERBOSE else AdaptyLogLevel.ERROR
        Adapty.activate(app, AdaptyConfig.Builder(BuildConfig.ADAPTY_PUBLIC_KEY).withCustomerUserId(customerUserId).build())
        analytics.setUserId(customerUserId)
        analytics.fetchAppInstanceId { it?.let(client::setFirebaseAppInstanceId) }
        return customerUserId
    }
}
