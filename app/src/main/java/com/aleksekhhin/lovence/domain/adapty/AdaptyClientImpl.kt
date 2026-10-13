package com.aleksekhhin.lovence.domain.adapty

import com.adapty.Adapty
import com.adapty.models.AdaptyExternalAttributionProvider
import com.adapty.models.AdaptyFlow
import com.adapty.models.AdaptyIntegrationIdentifier
import com.adapty.models.AdaptyProfileParameters
import com.adapty.models.AdaptyProfile
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import com.adapty.utils.TimeInterval
import com.adapty.utils.seconds
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

class AdaptyClientImpl : AdaptyClient {
    override suspend fun getFlow(placement: Placement): Result<AdaptyFlow> = suspendCancellableCoroutine { cont ->
        Adapty.getFlow(placement.id, loadTimeout = LOAD_TIMEOUT) { cont.resume(it.toResult()) }
    }

    /** Language code only ("ru", not "ru_BY"): the SDK matches the localization key exactly. */
    override suspend fun getFlowConfiguration(flow: AdaptyFlow): Result<AdaptyUI.FlowConfiguration> = suspendCancellableCoroutine { cont ->
        AdaptyUI.getFlowConfiguration(flow, Locale.getDefault().language, LOAD_TIMEOUT) { cont.resume(it.toResult()) }
    }

    override suspend fun getProfile(): Result<AdaptyProfile> = suspendCancellableCoroutine { cont ->
        Adapty.getProfile { cont.resume(it.toResult()) }
    }

    override suspend fun identify(userId: String): Result<Unit> = suspendCancellableCoroutine { cont ->
        Adapty.identify(userId) { error -> cont.resume(if (error == null) Result.success(Unit) else Result.failure(error)) }
    }

    override fun logShowFlow(flow: AdaptyFlow) = Adapty.logShowFlow(flow)

    override fun setOnProfileUpdated(callback: (AdaptyProfile) -> Unit) = Adapty.setOnProfileUpdatedListener { callback(it) }

    override fun setAppsFlyerId(id: String) = Adapty.setIntegrationIdentifier(AdaptyIntegrationIdentifier(AdaptyIntegrationIdentifier.Key.APPSFLYER_ID, id)) {}
    override fun setFirebaseAppInstanceId(id: String) = Adapty.setIntegrationIdentifier(AdaptyIntegrationIdentifier(AdaptyIntegrationIdentifier.Key.FIREBASE_APP_INSTANCE_ID, id)) {}
    override fun updateAppsFlyerAttribution(conversion: Map<String, Any>) = Adapty.updateExternalAttribution(conversion, AdaptyExternalAttributionProvider.APPSFLYER) {}
    override fun setMediaSource(value: String) = Adapty.updateProfile(AdaptyProfileParameters.Builder().withCustomAttribute("media_source", value).build()) {}

    private fun <T> AdaptyResult<T>.toResult(): Result<T> = when (this) {
        is AdaptyResult.Success -> Result.success(value)
        is AdaptyResult.Error -> Result.failure(error)
    }

    private companion object { val LOAD_TIMEOUT: TimeInterval = 10.seconds }
}

/** Access level ids as configured in the Adapty dashboard. */
internal fun AdaptyProfile.isSubscribed() = accessLevels[ACCESS_PREMIUM]?.isActive == true || hasWebPlan()
/** A plan bought on the website, claimed by email sign-in (iOS premium_web). */
internal fun AdaptyProfile.hasWebPlan() = accessLevels[ACCESS_PREMIUM_WEB]?.isActive == true
private const val ACCESS_PREMIUM = "premium"
private const val ACCESS_PREMIUM_WEB = "premium_web"
