package com.aleksekhhin.lovence.domain.auth

import com.aleksekhhin.lovence.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * The code-by-email service shared with iOS (`strp-strm.click/sendmailbox`). It mails a six-digit
 * code and returns the same code in the response, so the check happens on the device — exactly as
 * iOS does it. Nothing else is stored: the email only identifies a plan bought on the website.
 */
interface MailCodeService {
    /** Sends the code and returns it, or fails on a transport/API error. */
    suspend fun sendCode(email: String): Result<Int>
}

class MailCodeServiceImpl(private val baseUrl: String = BASE_URL, private val token: String = BuildConfig.MAIL_TOKEN) : MailCodeService {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sendCode(email: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("$baseUrl?email=${URLEncoder.encode(email, "UTF-8")}&app_code=$APP_CODE")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $token")
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }
            try {
                val code = conn.responseCode
                val text = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                require(code in 200..299) { "mail $code: $text" }
                json.parseToJsonElement(text).jsonObject["validationCode"]?.jsonPrimitive?.content?.toInt()
                    ?: error("no validationCode in $text")
            } finally {
                conn.disconnect()
            }
        }
    }

    private companion object {
        const val BASE_URL = "https://strp-strm.click/sendmailbox"
        const val APP_CODE = "Lovence"
        const val TIMEOUT_MS = 30_000
    }
}
