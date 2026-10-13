package com.aleksekhhin.lovence.domain.adapty

import com.adapty.models.AdaptyFlow
import com.adapty.models.AdaptyProfile
import com.adapty.ui.AdaptyUI

/** Flow placements this app reads. Ids are dashboard ids; never reuse one for a different type. */
enum class Placement(val id: String) { Onboarding("onboarding_placement"), Main("main_placement") }

/** Coroutine face of the Adapty SDK; the only place (with AdaptyInit and FlowScreen) that imports com.adapty. */
interface AdaptyClient {
    suspend fun getFlow(placement: Placement): Result<AdaptyFlow>
    suspend fun getFlowConfiguration(flow: AdaptyFlow): Result<AdaptyUI.FlowConfiguration>
    suspend fun getProfile(): Result<AdaptyProfile>
    /** Binds the Adapty profile to a real identity (email sign-in); the web plan, if any, follows it. */
    suspend fun identify(userId: String): Result<Unit>
    fun logShowFlow(flow: AdaptyFlow)
    fun setOnProfileUpdated(callback: (AdaptyProfile) -> Unit)
    fun setAppsFlyerId(id: String)
    fun setFirebaseAppInstanceId(id: String)
    fun updateAppsFlyerAttribution(conversion: Map<String, Any>)
    fun setMediaSource(value: String)
}
