package com.aleksekhhin.lovence

import android.app.Application
import com.aleksekhhin.lovence.di.allModules
import com.aleksekhhin.lovence.domain.programs.ProgramCatalog
import com.aleksekhhin.lovence.domain.adapty.FlowCache
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.sdk.AdaptyInit
import com.aleksekhhin.lovence.sdk.AmplitudeInit
import com.aleksekhhin.lovence.sdk.AppsFlyerInit
import com.aleksekhhin.lovence.sdk.SkarbInit
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.koin.android.ext.koin.androidContext
import com.aleksekhhin.lovence.service.notifications.NudgeNotifier
import com.aleksekhhin.lovence.service.notifications.NudgeScheduler
import org.koin.android.ext.android.get
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        ProgramCatalog.load(this); com.aleksekhhin.lovence.domain.portrait.PortraitCatalog.load(this)   // ~100 KB of JSON from assets; the screens read it synchronously
        startKoin { androidContext(this@App); modules(allModules) }
        get<NudgeNotifier>().ensureChannel()   // inline: a WorkManager wake-up has no first frame to defer to
        get<NudgeScheduler>().schedule()
        if (BuildConfig.DEBUG) FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = false
        val customerUserId = get<AdaptyInit>().initialize(this)
        // Before anything can log: Amplitude drops events sent to an uninitialised instance, and
        // the first of them (`web2app_open`) can arrive within milliseconds of AppsFlyer starting.
        get<AmplitudeInit>().initialize(this)
        // The device's own identity, so an ordinary user is not anonymous either. A web2app buyer
        // overwrites it moments later with the funnel's `user_id` (`WebFunnelRepository`), which is
        // the whole point — one id across FunnelFox, Adapty and Amplitude.
        get<AnalyticsRepository>().setUserId(customerUserId)
        get<SkarbInit>().initialize(this)
        // Before AppsFlyer, whose callbacks feed it: a stored web2app identity must be up before
        // the first payload arrives, and before the splash asks whether this is a web buyer.
        get<WebFunnelRepository>().start()
        get<AppsFlyerInit>().initialize(this, customerUserId)
        get<SubscriptionStateRepository>().start()
        get<FlowCache>().prefetch()
    }
}
