package com.aleksekhhin.lovence.sdk

import android.app.Application
import com.aleksekhhin.lovence.BuildConfig
import com.bitlica.skarbsdk.SkarbSDK

/** Subscription analytics. Boots after Adapty and before AppsFlyer, whose listener calls SkarbSDK.sendSource. Observable: Skarb reads Play Billing purchases itself. */
class SkarbInit {
    fun initialize(app: Application) {
        SkarbSDK.initialize(app = app, clientId = BuildConfig.SKARB_CLIENT_ID, isObservable = true, deviceId = null, amplitudeApiKey = null)
    }
}
