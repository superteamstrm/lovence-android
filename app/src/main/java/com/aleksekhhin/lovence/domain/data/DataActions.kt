package com.aleksekhhin.lovence.domain.data

import com.aleksekhhin.lovence.data.AppDatabase
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.journal.JournalRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.sos.ReasonsRepository
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** My data: a readable export of everything local, and delete-all. Server-side data comes with the backend. */
interface DataActions {
    suspend fun exportText(): String
    suspend fun deleteAll()

    /**
     * Settings → Delete Account. The same local wipe as [deleteAll], plus the one thing that makes
     * it an account: a web2app buyer is unlinked first (`WebFunnelRepository.unlink`), where
     * [deleteAll] leaves the link and the access alone. The user is then sent back to Welcome —
     * iOS does the same (`AccountDeletionService`). There is no server step (iOS's is a stub with
     * no endpoint behind it) and Adapty is not logged out: the web plan is not in this Adapty
     * account, and a Play purchase belongs to the Google account, not to this one.
     */
    suspend fun deleteAccount()
}

class DataActionsImpl(
    private val db: AppDatabase,
    private val prefs: PreferencesRepository,
    private val letters: UnsentLettersRepository,
    private val reasons: ReasonsRepository,
    private val journal: JournalRepository,
    private val noContact: NoContactRepository,
    private val webFunnel: com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository,
) : DataActions {
    override suspend fun exportText(): String {
        val f = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ENGLISH)
        val nc = noContact.state.first()
        return buildString {
            appendLine("Lovence — your data, exported ${f.format(Date())}"); appendLine()
            appendLine("No Contact: ${if (nc.isSetUp) "${nc.freeTotal} contact-free days since ${java.time.LocalDate.ofEpochDay(nc.startDay!!)}, ${nc.urgesHeldTotal} urges held, ${nc.contactsTotal} contacts" else "not set up"}"); appendLine()
            appendLine("Thought Journal (${journal.entries.first().size} entries)")
            journal.entries.first().forEach { e -> appendLine("- ${f.format(Date(e.createdAt))} · ${e.feelings.joinToString()} ${e.strengthBefore}→${e.strengthAfter}\n  Situation: ${e.situation}\n  Thought: ${e.thought}\n  ${e.distortion} · Reframe: ${e.reframe}") }
            appendLine(); appendLine("Unsent letters (${letters.letters.first().size})")
            letters.letters.first().forEach { l -> appendLine("- ${f.format(Date(l.createdAt))}\n  ${l.text}") }
            appendLine(); appendLine("Reasons it ended (${reasons.reasons.first().size})")
            reasons.reasons.first().forEach { r -> appendLine("- ${f.format(Date(r.createdAt))} · ${r.text}") }
        }
    }

    override suspend fun deleteAll() = withContext(Dispatchers.IO) {
        wipe()
        prefs.setHasSeenWelcome(true)
    }

    override suspend fun deleteAccount() = withContext(Dispatchers.IO) {
        webFunnel.unlink()
        wipe()
    }

    /**
     * Off the main thread, always: both callers launch from a Compose scope, and Room refuses
     * `clearAllTables` there by throwing — which crashed both Delete Account and "delete my data"
     * on the confirming tap (found on the emulator, 2026-12-08).
     */
    private fun wipe() {
        db.clearAllTables()
        prefs.clearAll()
    }
}
