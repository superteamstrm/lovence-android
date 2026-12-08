package com.aleksekhhin.lovence.domain.webfunnel

import android.util.Log
import com.aleksekhhin.lovence.BuildConfig

/**
 * One tag for the whole web2app path, debug builds only: `adb logcat -s Web2App`.
 *
 * The flow crosses four SDKs and two callbacks that can fire in either order, and every failure
 * mode in it is silent — a buyer who is not recognised sees a perfectly ordinary paywall, with
 * nothing in the log to say why. These lines are the difference between "it did not work" and
 * knowing which of the six steps dropped it.
 */
internal fun web2app(message: String) {
    if (BuildConfig.DEBUG) Log.i(TAG, message)
}

private const val TAG = "Web2App"
