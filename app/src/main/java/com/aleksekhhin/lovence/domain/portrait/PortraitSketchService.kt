package com.aleksekhhin.lovence.domain.portrait

import com.aleksekhhin.lovence.data.network.ProxyClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.HttpURLConnection
import java.net.URL

/** The drawing could not be made — the queue failed it, ran out of time, or answered without a picture. */
class SketchFailedException(message: String) : Exception(message)

/** Draws one sketch and returns the image bytes. Throws on any failure; the caller offers "try again". */
interface PortraitSketchService {
    suspend fun draw(prompt: String, model: String): ByteArray
}

/**
 * The proxy's image queue, the same contract iOS runs on: `queue/submit` → `queue/status/{id}`
 * until it is done → `queue/result/{id}` → the picture itself from the address in the result.
 * Checked live against the Android project on 2026-12-08 (a 896×1200 JPEG of about 290 KB).
 */
class PortraitSketchServiceImpl(
    private val proxy: ProxyClient,
    /** Fetches the finished picture from its address. A parameter so the queue logic is testable without a network. */
    private val download: suspend (String) -> ByteArray = ::downloadPicture,
) : PortraitSketchService {
    override suspend fun draw(prompt: String, model: String): ByteArray {
        val id = PortraitSketch.requestId(proxy.post(SUBMIT, PortraitSketch.submitBody(prompt, model)))
            ?: throw SketchFailedException("no request id")
        // Not withTimeout: its exception is a CancellationException, and a drawing that ran out
        // of time must read as a failure the screen can offer to retry, not as "cancelled".
        val completed = withTimeoutOrNull(TIMEOUT_MS) {
            while (true) {
                // A poll that did not get through is not an answer: the drawing is already paid
                // for and still being made, so keep asking until the ninety seconds are up.
                val status = try { PortraitSketch.status(proxy.get("$STATUS/$id")) } catch (e: CancellationException) { throw e } catch (_: Exception) { SketchStatus.Unknown }
                when (status) {
                    SketchStatus.Completed -> break
                    SketchStatus.Failed -> throw SketchFailedException("the queue failed the drawing")
                    else -> delay(POLL_MS)
                }
            }
            true
        }
        if (completed != true) throw SketchFailedException("timed out")
        val url = PortraitSketch.imageUrl(proxy.get("$RESULT/$id")) ?: throw SketchFailedException("no image in the result")
        return download(url)
    }

    private companion object {
        const val SUBMIT = "queue/submit"
        const val STATUS = "queue/status"
        const val RESULT = "queue/result"
        const val POLL_MS = 2_000L
        const val TIMEOUT_MS = 90_000L
    }
}

/** The picture sits on the model provider's own storage, public by address — no token goes there. */
private suspend fun downloadPicture(url: String): ByteArray = withContext(Dispatchers.IO) {
    val conn = (URL(url).openConnection() as HttpURLConnection).apply { connectTimeout = DOWNLOAD_TIMEOUT_MS; readTimeout = DOWNLOAD_TIMEOUT_MS }
    try {
        if (conn.responseCode !in 200..299) throw SketchFailedException("download ${conn.responseCode}")
        conn.inputStream.use { it.readBytes() }.takeIf { it.isNotEmpty() } ?: throw SketchFailedException("empty image")
    } finally { conn.disconnect() }
}

private const val DOWNLOAD_TIMEOUT_MS = 30_000
