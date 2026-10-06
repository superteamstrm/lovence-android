package com.aleksekhhin.lovence.data.network

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * The AI proxy authenticates with a Firebase ID token; an anonymous user is enough (team doc
 * "Подключение к AI API-прокси" §2). Signed in lazily, on the first request. This is identity for
 * the proxy only — Adapty/Analytics keep the stable per-install id.
 */
interface AuthTokenProvider { suspend fun token(forceRefresh: Boolean = false): String }

class FirebaseAuthTokenProvider(private val auth: FirebaseAuth) : AuthTokenProvider {
    override suspend fun token(forceRefresh: Boolean): String {
        val user = auth.currentUser ?: auth.signInAnonymously().await().user ?: error("anonymous sign-in returned no user")
        return user.getIdToken(forceRefresh).await().token ?: error("no id token")
    }
}
