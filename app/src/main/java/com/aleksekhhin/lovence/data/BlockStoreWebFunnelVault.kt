package com.aleksekhhin.lovence.data

import android.content.Context
import android.util.Log
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelPayload
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelVault
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelVaultCodec
import com.google.android.gms.auth.blockstore.Blockstore
import com.google.android.gms.auth.blockstore.DeleteBytesRequest
import com.google.android.gms.auth.blockstore.RetrieveBytesRequest
import com.google.android.gms.auth.blockstore.StoreBytesData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File

/**
 * [WebFunnelVault] on Google Play services Block Store — the only file that imports
 * `com.google.android.gms.auth.blockstore`.
 *
 * Block Store data stays on the device and survives an uninstall when the user has Backup on
 * (Settings › Google › Backup). Cloud backup is off: the entry may hold an email, and a reinstall
 * on the same device needs no cloud.
 *
 * Every call is best effort. No Play services, a slow bind, a refused request — each ends in
 * "nothing stored", never in a crash: the preferences copy still stands, and the link can always
 * be tapped again.
 */
class BlockStoreWebFunnelVault(private val context: Context) : WebFunnelVault {
    private val client by lazy { Blockstore.getClient(context) }

    /**
     * "Already asked on this install". In `noBackupFilesDir` on purpose: an uninstall deletes it
     * and Auto Backup never restores it, so a restored backup cannot convince a fresh install that
     * it has looked already.
     */
    private val readMarker get() = File(context.noBackupFilesDir, READ_MARKER)

    override suspend fun readOnceAfterInstall(): WebFunnelPayload? = withContext(Dispatchers.IO) {
        if (readMarker.exists()) return@withContext null
        guarded("read", READ_TIMEOUT_MS) {
            val request = RetrieveBytesRequest.Builder().setKeys(listOf(KEY)).build()
            val response = client.retrieveBytes(request).await()
            // Only after an answer: a timeout or an error leaves the question open for next launch.
            readMarker.createNewFile()
            WebFunnelVaultCodec.decode(response.blockstoreDataMap[KEY]?.bytes)
        }
    }

    override suspend fun save(identity: WebFunnelPayload) {
        val data = StoreBytesData.Builder()
            .setKey(KEY)
            .setBytes(WebFunnelVaultCodec.encode(identity))
            .setShouldBackupToCloud(false)
            .build()
        withContext(Dispatchers.IO) { guarded("write", WRITE_TIMEOUT_MS) { client.storeBytes(data).await() } }
    }

    override suspend fun clear() {
        val request = DeleteBytesRequest.Builder().setKeys(listOf(KEY)).build()
        withContext(Dispatchers.IO) { guarded("delete", WRITE_TIMEOUT_MS) { client.deleteBytes(request).await() } }
    }

    private suspend fun <T> guarded(what: String, timeoutMs: Long, call: suspend () -> T): T? = try {
        withTimeout(timeoutMs) { call() }
    } catch (_: TimeoutCancellationException) {
        Log.w(TAG, "Block Store $what timed out")
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Block Store $what failed: ${e.javaClass.simpleName}")
        null
    }

    private companion object {
        const val TAG = "Web2App"
        const val KEY = "com.aleksekhhin.lovence.web_funnel_identity"
        const val READ_MARKER = "web_funnel_vault_read"
        const val WRITE_TIMEOUT_MS = 3_000L

        /** Generous: on a cold device Play services can take seconds just to bind (measured in AI Baby Android). Nothing waits on it. */
        const val READ_TIMEOUT_MS = 15_000L
    }
}
