package com.aleksekhhin.lovence.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.net.HttpURLConnection
import java.net.URL

class ProxyException(val status: Int, body: String) : Exception("proxy $status: $body")

/**
 * JSON to and from `api-str.click/v1/<path>` with a Bearer Firebase token: POST for a request, GET
 * for the image queue's status and result. Retries once on 401 with a refreshed token. Plain HttpURLConnection: one endpoint, no need for a client library.
 * ponytail: no 429/502 backoff; add one retry with a 2 s delay if the proxy starts rate-limiting.
 */
interface ProxyClient {
    suspend fun post(path: String, body: JsonObject): JsonObject
    suspend fun get(path: String): JsonObject
}

class ProxyClientImpl(private val tokens: AuthTokenProvider, private val baseUrl: String = BASE_URL) : ProxyClient {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun post(path: String, body: JsonObject): JsonObject = request(path, body)
    override suspend fun get(path: String): JsonObject = request(path, null)

    private suspend fun request(path: String, body: JsonObject?): JsonObject = withContext(Dispatchers.IO) {
        val first = send(path, body, tokens.token())
        if (first.first == 401) send(path, body, tokens.token(forceRefresh = true)).let { parse(it) } else parse(first)
    }

    private fun parse(r: Pair<Int, String>): JsonObject {
        if (r.first !in 200..299) throw ProxyException(r.first, r.second.take(300))
        return json.parseToJsonElement(r.second) as? JsonObject ?: throw ProxyException(r.first, "not a JSON object")
    }

    /** A null [body] is a GET. */
    private fun send(path: String, body: JsonObject?, token: String): Pair<Int, String> {
        val conn = (URL("$baseUrl/$path").openConnection() as HttpURLConnection).apply {
            requestMethod = if (body == null) "GET" else "POST"; connectTimeout = TIMEOUT_MS; readTimeout = TIMEOUT_MS; doOutput = body != null
            if (body != null) setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
        }
        return try {
            if (body != null) conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() } ?: ""
            code to text
        } finally { conn.disconnect() }
    }

    companion object {
        /** Base domain from the team doc; the per-app domain, if any, replaces this one constant. */
        const val BASE_URL = "https://ii.aleh-android.click/v1"   // Android proxy domain, live since 2026-10-12; api-str.click still answers the same
        const val TIMEOUT_MS = 60_000
    }
}
