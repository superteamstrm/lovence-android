package com.aleksekhhin.lovence.modules.flow

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adapty.errors.AdaptyError
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyProfile
import com.adapty.models.AdaptyPurchaseResult
import com.adapty.ui.AdaptyFlowScreen
import com.adapty.ui.AdaptyUI
import com.adapty.ui.listeners.AdaptyFlowDefaultEventListener
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.isSubscribed
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Renders an Adapty Flow Builder flow full screen. Translates SDK events into plain ViewModel calls. */
@Composable
fun FlowScreen(placement: Placement, afterOnboarding: Boolean = false, vm: FlowViewModel = koinViewModel { parametersOf(placement, afterOnboarding) }) {
    val state by vm.state.collectAsStateWithLifecycle()
    val bg = LovenceTheme.colors.bg
    val listener = remember(vm) {
        object : AdaptyFlowDefaultEventListener() {
            override fun onActionPerformed(action: AdaptyUI.Action, context: Context) {
                when (action) {
                    is AdaptyUI.Action.Close -> vm.onClose()
                    is AdaptyUI.Action.Custom -> vm.onCustomAction(action.customId)
                    is AdaptyUI.Action.OpenUrl -> runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, action.url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    else -> Unit
                }
            }
            override fun onPurchaseFinished(purchaseResult: AdaptyPurchaseResult, product: AdaptyPaywallProduct, context: Context) {
                if (purchaseResult is AdaptyPurchaseResult.Success) vm.onPurchased()
            }
            override fun onRestoreSuccess(profile: AdaptyProfile, context: Context) = vm.onRestored(profile.isSubscribed())
            override fun onError(error: AdaptyError, context: Context) = vm.onError()
            /** System back never leaves the user stuck: it means "close" for a paywall and nothing for the onboarding. */
            override fun onBackPressed(context: Context): Boolean { if (placement != Placement.Onboarding) vm.onClose(); return true }
        }
    }
    Box(Modifier.fillMaxSize().background(bg)) {
        when (val s = state) {
            FlowUiState.Loading -> Unit   // the system splash / previous screen is still on top; nothing to draw
            is FlowUiState.Ready -> AdaptyFlowScreen(flowConfiguration = s.config, products = null, eventListener = listener)
        }
    }
}
