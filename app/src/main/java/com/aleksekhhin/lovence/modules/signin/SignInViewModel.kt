package com.aleksekhhin.lovence.modules.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.domain.adapty.AdaptyClient
import com.aleksekhhin.lovence.domain.adapty.hasWebPlan
import com.aleksekhhin.lovence.domain.auth.MailCodeService
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SignInStep { Email, Code, Done }

/** Which message the screen shows under the field, if any. */
enum class SignInAlert { None, BadCode, TooManyAttempts, NoPlan, Network }

data class SignInState(
    val step: SignInStep = SignInStep.Email,
    val email: String = "",
    val code: String = "",
    val busy: Boolean = false,
    val alert: SignInAlert = SignInAlert.None,
    val resendIn: Int = 0,
    val foundPlan: Boolean = false,
)

/**
 * Email sign-in, ported from iOS: the service mails a six-digit code and returns it, the device
 * compares, then Adapty is identified by the email so a plan bought on the website follows the
 * profile. The app itself is free, so nothing here gates content.
 */
class SignInViewModel(
    private val mail: MailCodeService,
    private val adapty: AdaptyClient,
    private val analytics: AnalyticsRepository,
    private val nav: NavigationManager,
    private val webFunnel: WebFunnelRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SignInState())
    val state = _state.asStateFlow()
    private var expected: Int? = null
    private var attempts = 0

    val canSend get() = _state.value.email.trim().matches(EMAIL) && !_state.value.busy
    val canVerify get() = _state.value.code.length == CODE_LENGTH && !_state.value.busy

    fun email(value: String) = _state.update { it.copy(email = value, alert = SignInAlert.None) }
    fun code(value: String) = _state.update { it.copy(code = value.filter(Char::isDigit).take(CODE_LENGTH), alert = SignInAlert.None) }

    fun send() {
        if (!canSend) return
        _state.update { it.copy(busy = true, alert = SignInAlert.None) }
        viewModelScope.launch {
            mail.sendCode(_state.value.email.trim())
                .onSuccess { c ->
                    expected = c
                    attempts = 0
                    _state.update { it.copy(busy = false, step = SignInStep.Code, code = "") }
                    startCooldown()
                }
                .onFailure { _state.update { it.copy(busy = false, alert = SignInAlert.Network) } }
        }
    }

    fun verify() {
        if (!canVerify) return
        val expectedCode = expected ?: return _state.update { it.copy(alert = SignInAlert.TooManyAttempts) }
        if (_state.value.code.toIntOrNull() != expectedCode) {
            attempts++
            if (attempts >= MAX_ATTEMPTS) { expected = null; _state.update { it.copy(code = "", alert = SignInAlert.TooManyAttempts) } }
            else _state.update { it.copy(code = "", alert = SignInAlert.BadCode) }
            return
        }
        _state.update { it.copy(busy = true, alert = SignInAlert.None) }
        viewModelScope.launch {
            val email = _state.value.email.trim()
            adapty.identify(email)
                .onSuccess {
                    val plan = adapty.getProfile().getOrNull()?.hasWebPlan() == true
                    // Remember the buyer as a web user, so Settings offers the FunnelFox
                    // cancellation funnel instead of Google Play, and so the unlock survives the
                    // profile being reloaded. Only on a real plan: `isWebUser` opens the paywall
                    // gate by itself, so marking an email that bought nothing would hand the app
                    // out to anyone who types one. The identity is the email because that is what
                    // `identify` just matched the profile by.
                    if (plan) webFunnel.link(mapOf("ffkey" to email, "email" to email), source = "sign_in")
                    analytics.logEvent(Event.sign_in_finished, mapOf("plan" to plan))
                    _state.update { it.copy(busy = false, step = SignInStep.Done, foundPlan = plan) }
                }
                .onFailure { _state.update { it.copy(busy = false, alert = SignInAlert.Network) } }
        }
    }

    fun resend() { if (_state.value.resendIn == 0) send() }

    private fun startCooldown() {
        viewModelScope.launch {
            for (left in COOLDOWN_S downTo 0) { _state.update { it.copy(resendIn = left) }; delay(1_000) }
        }
    }

    fun back() {
        if (_state.value.step == SignInStep.Code) _state.update { it.copy(step = SignInStep.Email, code = "", alert = SignInAlert.None) } else nav.goBack()
    }

    fun close() = nav.goBack()

    private companion object {
        val EMAIL = Regex("^[^@\\s]+@[^@\\s.]+\\.[^@\\s]+$")
        const val CODE_LENGTH = 6
        const val MAX_ATTEMPTS = 5
        const val COOLDOWN_S = 30
    }
}
