package com.aleksekhhin.lovence.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64

/** The two Cloud Functions behind the Android Firebase project (team doc API.md, "Lovence Backend API"). Names are case-sensitive. */
enum class BackendFunction(val url: String) {
    LovePalm("https://us-central1-lovence---android-alehin.cloudfunctions.net/lovePalm"),
    FlirtOne("https://us-central1-lovence---android-alehin.cloudfunctions.net/flirtOne"),
}

class BackendException(val status: Int, message: String) : Exception("backend $status: $message") {
    /** 422 = the model refused this content; retrying with the same image is pointless (API.md). */
    val isContentRefused get() = status == 422
    val isTooLarge get() = status == 413
}

data class EncodedImage(val jpeg: ByteArray)

/** POST `{ prompt, images }` with a Firebase ID token, unwrap `{ result }`. Retries once on 401 (fresh token) and once on 429/502 (2 s). */
interface BackendClient { suspend fun send(fn: BackendFunction, prompt: String, images: List<EncodedImage>): JsonObject }

class BackendClientImpl(private val tokens: AuthTokenProvider) : BackendClient {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun send(fn: BackendFunction, prompt: String, images: List<EncodedImage>): JsonObject = withContext(Dispatchers.IO) {
        val body = buildJsonObject {
            put("prompt", prompt)
            put("images", buildJsonArray { images.forEach { img -> add(buildJsonObject { put("mimeType", "image/jpeg"); put("data", Base64.getEncoder().encodeToString(img.jpeg)) }) } })
        }.toString().toByteArray()
        var (code, text) = post(fn.url, body, tokens.token())
        if (code == 401) { val r = post(fn.url, body, tokens.token(forceRefresh = true)); code = r.first; text = r.second }
        if (code == 429 || code == 502) { delay(2_000); val r = post(fn.url, body, tokens.token()); code = r.first; text = r.second }
        if (code !in 200..299) throw BackendException(code, runCatching { json.parseToJsonElement(text).jsonObject["error"]?.jsonPrimitive?.content }.getOrNull() ?: text.take(200))
        json.parseToJsonElement(text).jsonObject["result"]?.jsonObject ?: throw BackendException(code, "no result in response")
    }

    private fun post(url: String, body: ByteArray, token: String): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 30_000; readTimeout = TIMEOUT_MS; doOutput = true
            setRequestProperty("Content-Type", "application/json"); setRequestProperty("Authorization", "Bearer $token")
        }
        return try {
            conn.outputStream.use { it.write(body) }
            val code = conn.responseCode
            code to ((if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() } ?: "")
        } finally { conn.disconnect() }
    }

    companion object { /** Functions run up to 120 s; lovePalm measured 18 s, flirtOne up to 40 s (API.md). */ const val TIMEOUT_MS = 100_000 }
}
