package com.aleksekhhin.lovence.domain.data

import com.aleksekhhin.lovence.data.AppDatabase
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.journal.JournalRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.sos.ReasonsRepository
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** My data: a readable export of everything local, and delete-all. Server-side data comes with the backend. */
interface DataActions {
    suspend fun exportText(): String
    suspend fun deleteAll()

    /**
     * Settings → Delete Account. Same local wipe as [deleteAll], but the user is sent back to
     * Welcome instead of staying in the app — iOS does the same (`AccountDeletionService`, PHASE 4
     * hands off to onboarding). The server step iOS runs first is skipped: it only applies to web
     * accounts (`guard let webUserId`), and Android has no web identity yet. Adapty is not logged
     * out either — nothing to unlink while the app has no purchases on Play.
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

    override suspend fun deleteAll() {
        wipe()
        prefs.setHasSeenWelcome(true)
    }

    override suspend fun deleteAccount() = wipe()

    private suspend fun wipe() {
        db.clearAllTables()
        prefs.clearAll()
    }
}
