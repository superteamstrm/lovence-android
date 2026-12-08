package com.aleksekhhin.lovence.sdk

import android.app.Application
import com.aleksekhhin.lovence.BuildConfig
import com.aleksekhhin.lovence.domain.adapty.AdaptyClient
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelPayload
import com.aleksekhhin.lovence.domain.webfunnel.web2app
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import com.appsflyer.AppsFlyerLib
import com.appsflyer.share.AppsFlyerConversionListener
import com.appsflyer.share.deeplink.DeepLinkResult
import com.bitlica.skarbsdk.SkarbSDK
import com.bitlica.skarbsdk.model.SKBroker
import org.json.JSONObject

/**
 * Attribution. Boots after Adapty and Skarb: the conversion listener forwards into both. AppsFlyer 7.x API:
 * the listener lives in `com.appsflyer.share`, `start()` takes no context, and the customer id is
 * set with `setCustomerUserId` before `start()` (7.0 removed `waitForCustomerUserId`).
 *
 * It is also where web2app arrives. A FunnelFox OneLink (`pid=fnlfx`) reaches the app by two
 * routes and either may be first:
 *  - **deferred** — the buyer installed through the link, so the identity rides in the install's
 *    conversion data (`onConversionDataSuccess`);
 *  - **resolved** — the app was already installed and the link was tapped, which is Unified Deep
 *    Linking (`subscribeForDeepLink`).
 *
 * Both hand their parameters to [WebFunnelRepository], which ignores a repeat of an identity it
 * already holds. Every path that is *not* a web funnel link reports [WebFunnelRepository.noLink]
 * so the splash stops waiting instead of burning its whole timeout on an ordinary install.
 */
class AppsFlyerInit(private val adapty: AdaptyClient, private val webFunnel: WebFunnelRepository) {
    fun initialize(app: Application, customerUserId: String) {
        val af = AppsFlyerLib.getInstance()
        val listener = object : AppsFlyerConversionListener {
            override fun onConversionDataSuccess(conversionInfo: MutableMap<String, Any>?) {
                af.getAppsFlyerUID(app)?.let(adapty::setAppsFlyerId)
                conversionInfo?.let { info ->
                    // Attribution only: the buyer's email and ids stay out of Skarb and Adapty.
                    val attribution = WebFunnelPayload.withoutIdentity(info)
                    SkarbSDK.sendSource(broker = SKBroker.Appsflyer, features = attribution, brokerUserID = af.getAppsFlyerUID(app))
                    adapty.updateAppsFlyerAttribution(attribution)
                    (info["media_source"] as? String)?.let(adapty::setMediaSource)
                }
                // The deferred route. Conversion data is re-delivered on every launch, so this is
                // only ever a repeat for an already-linked buyer — which the repository absorbs.
                val info = conversionInfo.orEmpty()
                val isClick = WebFunnelPayload.isWebFunnelClick(info)
                web2app("appsflyer conversion: isWebFunnelClick=$isClick data=$info")
                if (isClick) webFunnel.link(info, source = SOURCE_CONVERSION)
                else webFunnel.noLink()
            }

            override fun onConversionDataFail(error: String?) {
                web2app("appsflyer conversion FAILED: $error")
                webFunnel.noLink()
            }
        }
        af.setDebugLog(BuildConfig.DEBUG)
        af.init(BuildConfig.APPSFLYER_DEV_KEY, listener, app)
        // Before start(), as AppsFlyer requires: a link resolved earlier than the subscription is
        // not replayed.
        af.subscribeForDeepLink { result -> onDeepLink(result) }
        af.setCustomerUserId(customerUserId)
        af.registerSessionReadyListener { }   // 7.x logs a warning without one; nothing to do when the session is ready
        af.start()
    }

    /** The resolved route: a real tap on the web funnel's link while the app was installed. */
    private fun onDeepLink(result: DeepLinkResult) {
        web2app("appsflyer deeplink: status=${result.status} value=${result.deepLink?.deepLinkValue}")
        if (result.status != DeepLinkResult.Status.FOUND) {
            webFunnel.noLink()
            return
        }
        val link = result.deepLink
        if (link == null) {
            webFunnel.noLink()
            return
        }
        // `deep_link_value` is the JSON FunnelFox fills in; the click event carries the flat
        // parameters (`pid`, `ffkey`, `email`) the payload parser falls back to.
        val parameters = buildMap<String, Any?> {
            putAll(link.clickEvent.toMap())
            link.deepLinkValue?.let { put(KEY_DEEP_LINK_VALUE, it) }
        }
        web2app("appsflyer deeplink params: $parameters")
        if (WebFunnelPayload.isWebFunnelClick(parameters) || WebFunnelPayload.from(parameters) != null) {
            webFunnel.link(parameters, source = SOURCE_DEEPLINK)
        } else {
            webFunnel.noLink()
        }
    }

    private fun JSONObject?.toMap(): Map<String, Any?> {
        if (this == null) return emptyMap()
        return keys().asSequence().associateWith { key -> if (isNull(key)) null else opt(key) }
    }

    private companion object {
        const val KEY_DEEP_LINK_VALUE = "deep_link_value"
        const val SOURCE_CONVERSION = "conversion"
        const val SOURCE_DEEPLINK = "deeplink"
    }
}
