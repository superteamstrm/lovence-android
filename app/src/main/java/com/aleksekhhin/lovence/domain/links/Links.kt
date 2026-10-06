package com.aleksekhhin.lovence.domain.links

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.aleksekhhin.lovence.R

/** Public URLs and the support address. One place, so a change of domain is one edit. */
object Links {
    const val PRIVACY = "https://gamecoderpg.online/privacy-policy/"
    const val TERMS = "https://gamecoderpg.online/terms-of-service/"
    const val REFUND = "https://gamecoderpg.online/refund-policy/"
    const val SUPPORT_EMAIL = "help@gamecoderpg.online"

    fun open(context: Context, url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    }

    fun openSupportMail(context: Context) {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:$SUPPORT_EMAIL".toUri()).putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.support_mail_subject))
        runCatching { context.startActivity(intent) }
    }
}
