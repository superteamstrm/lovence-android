package com.aleksekhhin.lovence.domain.adapty

import com.adapty.models.AdaptyFlow
import com.adapty.models.AdaptyProfile
import com.adapty.ui.AdaptyUI

/** Flow placements this app reads. Ids are dashboard ids; never reuse one for a different type. */
enum class Placement(val id: String) {
    Onboarding("onboarding_placement"),
    Main("main_placement"),

    /** The two features that spend tokens per use. Ids match iOS `AdaptyConstants.PlacementID`. */
    LovePalm("love_palm"),
    FlirtOne("flirtone"),

    /** The Future Love sketch: one paid image request per drawing (iOS `portrait`). */
    Portrait("portrait"),

    /**
     * Config only — never rendered. Its remote config is served per Adapty audience, which is how
     * a Play reviewer is recognised: the review audience gets `review.free_access`, everyone else
     * does not. Same shape as the other apps (`collage-android`), minus the keys we have nothing
     * to switch: no promo paywall, no rate prompt, no runtime log level.
     */
    GeneralConfig("general.config"),
    ;

    /**
     * Where to send the user when this placement is missing from the dashboard. Without it a
     * paid flow whose placement was never configured would simply be handed out for free
     * (iOS `PlacementID.fallback`). If the fallback is missing too, the gate stays closed
     * ([Admission.Closed]): these are paid requests, and iOS refuses them the same way.
     */
    val fallback: Placement? get() = when (this) { LovePalm, FlirtOne, Portrait -> Main; Onboarding, Main, GeneralConfig -> null }
}

/** Coroutine face of the Adapty SDK; the only place (with AdaptyInit and FlowScreen) that imports com.adapty. */
interface AdaptyClient {
    /**
     * [revalidate] re-checks audience membership instead of trusting the cache. Needed by the
     * config placement: a cached `free_access` must not keep unlocking the app after the device
     * has left the review audience.
     */
    suspend fun getFlow(placement: Placement, revalidate: Boolean = false): Result<AdaptyFlow>
    suspend fun getFlowConfiguration(flow: AdaptyFlow): Result<AdaptyUI.FlowConfiguration>
    suspend fun getProfile(): Result<AdaptyProfile>
    /** Binds the Adapty profile to the web2app identity (the FunnelFox link's `user_id`); the web plan, if this account ever holds it, follows. */
    suspend fun identify(userId: String): Result<Unit>
    /**
     * The FunnelFox profile id the cancellation funnel recognises the buyer by, read from the
     * profile's custom attributes. [attributeOverride] is the remote-config escape hatch
     * (`ff_fpid_attribute`) for when the attribute is not named `fnlfx_profile_id`.
     */
    suspend fun funnelFoxProfileId(attributeOverride: String?): String?
    fun logShowFlow(flow: AdaptyFlow)
    fun setOnProfileUpdated(callback: (AdaptyProfile) -> Unit)
    fun setAppsFlyerId(id: String)
    fun setFirebaseAppInstanceId(id: String)
    fun updateAppsFlyerAttribution(conversion: Map<String, Any>)
    fun setMediaSource(value: String)
}
