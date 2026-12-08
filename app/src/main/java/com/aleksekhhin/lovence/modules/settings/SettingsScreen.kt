package com.aleksekhhin.lovence.modules.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.ThumbUpOffAlt
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.data.DataActions
import com.aleksekhhin.lovence.domain.links.Links
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppSheet
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SettingsRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository

/**
 * Settings — the iOS screen (`RDSettingsView`) brought over: Support, Legal, then Account with the
 * destructive row in its own card. Sign In sits where iOS keeps it, behind the same
 * `settings.web_subscription` switch as the Welcome entry, so one flag in the dashboard opens or
 * closes both doors at once. Manage Subscription lives on Profile here rather than in Settings.
 * Delete Account is never gated — on iOS that is Apple 5.1.1(v); Google Play's data-deletion
 * policy asks the same of us.
 */
@Composable
fun SettingsScreen(
    nav: NavigationManager = koinInject(),
    actions: DataActions = koinInject(),
    subscription: SubscriptionStateRepository = koinInject(),
    webFunnel: WebFunnelRepository = koinInject(),
) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    // The Welcome lede doubles as the share blurb — same sentence, already in all 62 locales.
    val shareText = stringResource(R.string.welcome_lede)
    val cfg by subscription.config.collectAsStateWithLifecycle()
    val isWebUser by webFunnel.isWebUser.collectAsStateWithLifecycle()
    val showSignIn = cfg.webSubscription && !isWebUser

    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.settings_title), NavLeading.Back, nav::goBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.section),
        ) {
            PageHeader(stringResource(R.string.settings_h1), stringResource(R.string.settings_lede))

            Column {
                SectionHeader(stringResource(R.string.settings_support))
                SurfaceCard(padding = false) {
                    SettingsRow(stringResource(R.string.settings_feedback), Icons.Outlined.MailOutline, { Links.openSupportMail(ctx) }, subtitle = stringResource(R.string.settings_feedback_sub), first = true)
                    SettingsRow(stringResource(R.string.settings_rate), Icons.Outlined.ThumbUpOffAlt, { Links.openPlayListing(ctx) }, subtitle = stringResource(R.string.settings_rate_sub))
                    SettingsRow(stringResource(R.string.settings_share), Icons.Outlined.IosShare, { Links.share(ctx, shareText) }, subtitle = stringResource(R.string.settings_share_sub))
                }
            }

            Column {
                SectionHeader(stringResource(R.string.settings_legal))
                SurfaceCard(padding = false) {
                    SettingsRow(stringResource(R.string.settings_privacy), Icons.Outlined.VerifiedUser, { Links.open(ctx, Links.PRIVACY) }, first = true)
                    SettingsRow(stringResource(R.string.settings_terms), Icons.Outlined.Description, { Links.open(ctx, Links.TERMS) })
                }
            }

            Column {
                SectionHeader(stringResource(R.string.settings_account))
                SurfaceCard(padding = false) {
                    // Mutually exclusive with Manage Subscription on Profile, as on iOS: either we
                    // do not know this buyer's web identity and offer the way in, or we do and
                    // offer the portal. Hidden entirely while `web_subscription` is off, because
                    // then there is no web plan to claim.
                    if (showSignIn) {
                        SettingsRow(stringResource(R.string.settings_sign_in), Icons.AutoMirrored.Outlined.Login, { nav.navigate(Route.SignIn) }, subtitle = stringResource(R.string.settings_sign_in_sub), first = true)
                    }
                    SettingsRow(stringResource(R.string.settings_delete), Icons.Outlined.DeleteOutline, { confirmDelete = true }, subtitle = stringResource(R.string.settings_delete_sub), chevron = false, danger = true, first = !showSignIn)
                }
            }

            Text(stringResource(R.string.settings_data_note), style = t.footnote, color = c.textMuted)
            Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
        }
    }

    if (confirmDelete) AppSheet(stringResource(R.string.settings_delete_title), { confirmDelete = false }) {
        Text(stringResource(R.string.settings_delete_body), style = t.body, color = c.textMuted)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(stringResource(R.string.settings_delete_cta), {
                confirmDelete = false
                // replace, not popToShell: the account is gone, so the stack behind this screen
                // describes a user that no longer exists.
                scope.launch { actions.deleteAccount(); nav.replace(Route.Welcome) }
            }, variant = ButtonVariant.Sos)
            AppButton(stringResource(R.string.settings_delete_keep), { confirmDelete = false }, variant = ButtonVariant.Quiet)
        }
    }
}
