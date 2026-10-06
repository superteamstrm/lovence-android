package com.aleksekhhin.lovence.sdk

import android.app.Application
import com.aleksekhhin.lovence.BuildConfig
import com.aleksekhhin.lovence.domain.adapty.AdaptyClient
import com.appsflyer.AppsFlyerLib
import com.appsflyer.share.AppsFlyerConversionListener
import com.bitlica.skarbsdk.SkarbSDK
import com.bitlica.skarbsdk.model.SKBroker

/**
 * Attribution. Boots after Adapty and Skarb: the conversion listener forwards into both. AppsFlyer 7.x API:
 * the listener lives in `com.appsflyer.share`, `start()` takes no context, and the customer id is
 * set with `setCustomerUserId` before `start()` (7.0 removed `waitForCustomerUserId`).
 */
class AppsFlyerInit(private val adapty: AdaptyClient) {
    fun initialize(app: Application, customerUserId: String) {
        val af = AppsFlyerLib.getInstance()
        val listener = object : AppsFlyerConversionListener {
            override fun onConversionDataSuccess(conversionInfo: MutableMap<String, Any>?) {
                af.getAppsFlyerUID(app)?.let(adapty::setAppsFlyerId)
                conversionInfo?.let { info ->
                    SkarbSDK.sendSource(broker = SKBroker.Appsflyer, features = info, brokerUserID = af.getAppsFlyerUID(app))
                    adapty.updateAppsFlyerAttribution(info)
                    (info["media_source"] as? String)?.let(adapty::setMediaSource)
                }
            }
            override fun onConversionDataFail(error: String?) = Unit
        }
        af.setDebugLog(BuildConfig.DEBUG)
        af.init(BuildConfig.APPSFLYER_DEV_KEY, listener, app)
        af.setCustomerUserId(customerUserId)
        af.registerSessionReadyListener { }   // 7.x logs a warning without one; nothing to do when the session is ready
        af.start()
    }
}
