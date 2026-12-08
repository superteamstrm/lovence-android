package com.aleksekhhin.lovence.di

import android.content.Context
import androidx.room.Room
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.network.AuthTokenProvider
import com.aleksekhhin.lovence.data.network.FirebaseAuthTokenProvider
import com.aleksekhhin.lovence.data.network.ProxyClient
import com.aleksekhhin.lovence.data.network.ProxyClientImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.aleksekhhin.lovence.data.AppDatabase
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.data.PreferencesRepositoryImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { androidContext().getSharedPreferences(androidContext().packageName, Context.MODE_PRIVATE) }
    single { PreferencesRepositoryImpl(prefs = get()) } bind PreferencesRepository::class
    // web2app: the identity's second copy, the one that survives a reinstall.
    single { com.aleksekhhin.lovence.data.BlockStoreWebFunnelVault(androidContext()) } bind com.aleksekhhin.lovence.domain.webfunnel.WebFunnelVault::class
    single { AnalyticsRepository(Firebase.analytics, get()) }
    single { FirebaseAuthTokenProvider(FirebaseAuth.getInstance()) } bind AuthTokenProvider::class   // FirebaseAuth is not a Koin definition (same reason as FirebaseAnalytics)
    single { ProxyClientImpl(get()) } bind ProxyClient::class   // FirebaseAnalytics itself is not a Koin definition: verify() cannot reflect its internal ctor
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "lovence.db").addMigrations(com.aleksekhhin.lovence.data.MIGRATION_1_2).build() }
    single { get<AppDatabase>().letters() }
    single { get<AppDatabase>().reasons() }
    single { get<AppDatabase>().urges() }
    single { get<AppDatabase>().noContactLog() }
    single { get<AppDatabase>().journal() }
    single { get<AppDatabase>().checkIns() }
    single { get<AppDatabase>().programs() }
    single { get<AppDatabase>().findWords() }
    single { com.aleksekhhin.lovence.data.network.ImageEncoder(androidContext()) }
    single { com.aleksekhhin.lovence.data.network.BackendClientImpl(get()) } bind com.aleksekhhin.lovence.data.network.BackendClient::class
}
