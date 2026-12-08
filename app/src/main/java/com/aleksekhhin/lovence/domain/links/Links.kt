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

    /** The store listing, built from the running package so it cannot drift from applicationId. */
    fun openPlayListing(context: Context) {
        open(context, "https://play.google.com/store/apps/details?id=${context.packageName}")
    }

    fun share(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "$text https://play.google.com/store/apps/details?id=${context.packageName}")
        }
        runCatching { context.startActivity(Intent.createChooser(send, null)) }
    }

    /** [address] lets a web2app buyer be routed to their own support mailbox (`ff_web_support`). */
    fun openSupportMail(context: Context, address: String = SUPPORT_EMAIL) {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:$address".toUri()).putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.support_mail_subject))
        runCatching { context.startActivity(intent) }
    }
}
