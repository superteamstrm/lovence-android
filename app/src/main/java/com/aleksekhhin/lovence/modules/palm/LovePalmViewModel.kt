package com.aleksekhhin.lovence.modules.palm

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.network.BackendException
import com.aleksekhhin.lovence.data.network.ImageEncoder
import com.aleksekhhin.lovence.domain.adapty.Admission
import com.aleksekhhin.lovence.domain.adapty.PaywallGate
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.palm.PalmReading
import com.aleksekhhin.lovence.domain.palm.PalmService
import com.aleksekhhin.lovence.domain.palm.PalmSide
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PalmStep {
    data object Intro : PalmStep
    data object Capture : PalmStep
    data class Review(val photo: Bitmap) : PalmStep
    data class Loading(val photo: Bitmap) : PalmStep
    data class Result(val reading: PalmReading) : PalmStep
    data class Error(val refused: Boolean, val photo: Bitmap) : PalmStep
}

/**
 * Love Palm: consent → photo → reading. The photo lives only in memory and is dropped as soon as
 * the reading (or the error) is back.
 *
 * The reading itself costs tokens, so it sits behind [PaywallGate] — same point as iOS, right
 * after the photo is confirmed and before the request goes out. Nothing inside the result is
 * gated: once the reading is paid for, every block of it is readable.
 */
class LovePalmViewModel(
    private val palm: PalmService,
    private val encoder: ImageEncoder,
    private val nav: NavigationManager,
    private val subscription: SubscriptionStateRepository,
    private val gate: PaywallGate,
) : ViewModel() {
    val step = MutableStateFlow<PalmStep>(PalmStep.Intro)
    val side = MutableStateFlow(PalmSide.Either)
    val stage = MutableStateFlow(0)   // loading steps done so far
    val subscribed = subscription.state.map { it.isSubscribed }.stateIn(viewModelScope, SharingStarted.Eagerly, subscription.state.value.isSubscribed)
    private var job: Job? = null
    private var waitingForPurchase: Job? = null

    fun start() = step.update { PalmStep.Capture }
    fun pickSide(s: PalmSide) = side.update { s }
    fun photoTaken(bitmap: Bitmap?) { if (bitmap != null) step.update { PalmStep.Review(bitmap) } }
    fun photoPicked(uri: Uri?) { uri?.let { encoder.load(it) }?.let { b -> step.update { PalmStep.Review(b) } } }
    fun retake() { stopWaitingForPurchase(); step.update { PalmStep.Capture } }
    fun cancel() { job?.cancel(); job = null; stopWaitingForPurchase(); step.update { PalmStep.Capture } }
    fun openPaywall() = nav.navigate(Route.Flow(Placement.Main.name))

    /**
     * What the "use this photo" button calls. Entitled users go straight to [read]; everyone else
     * meets the paywall and the reading starts by itself once the purchase lands, so a user who
     * has just paid is not asked to press the button a second time.
     *
     * The wait is cancelled as soon as the screen moves off Review, and it checks the step again
     * before firing: coming back without buying and then subscribing from Profile half an hour
     * later must not start a reading nobody asked for.
     */
    fun usePhoto(photo: Bitmap) {
        stopWaitingForPurchase()
        waitingForPurchase = viewModelScope.launch {
            when (val admission = gate.admit(Placement.LovePalm)) {
                Admission.Open -> read(photo)
                Admission.Closed -> Unit   // no paywall could be loaded: a paid reading is not handed out for free
                is Admission.Paywall -> {
                    nav.navigate(Route.Flow(admission.placement.name))
                    subscription.state.first { it.isSubscribed }
                    if (step.value is PalmStep.Review) read(photo)
                }
            }
        }
    }

    private fun stopWaitingForPurchase() { waitingForPurchase?.cancel(); waitingForPurchase = null }

    /** The request itself. Called by [usePhoto] once paid for, and by "try again" after a failed reading — a retry of something already paid for is not gated again (iOS does the same). */
    fun read(photo: Bitmap) {
        step.update { PalmStep.Loading(photo) }; stage.value = 0
        job = viewModelScope.launch {
            val ticker = launch { repeat(3) { kotlinx.coroutines.delay(900); stage.update { it + 1 } } }
            val result = runCatching { palm.read(photo, side.value) }
            ticker.join()
            result.onSuccess { r -> step.update { PalmStep.Result(r) } }
                .onFailure { e -> if (e !is kotlinx.coroutines.CancellationException) step.update { PalmStep.Error(refused = (e as? BackendException)?.isContentRefused == true, photo = photo) } }
        }
    }

    fun back() { when (step.value) { is PalmStep.Capture -> step.update { PalmStep.Intro }; is PalmStep.Review, is PalmStep.Error -> step.update { PalmStep.Capture }; else -> nav.goBack() } }
    fun finish() = nav.goBack()
}
