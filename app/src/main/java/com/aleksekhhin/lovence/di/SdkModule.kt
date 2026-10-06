package com.aleksekhhin.lovence.di

import com.aleksekhhin.lovence.domain.adapty.AdaptyClient
import com.aleksekhhin.lovence.domain.adapty.AdaptyClientImpl
import com.aleksekhhin.lovence.domain.adapty.FlowCache
import com.aleksekhhin.lovence.domain.adapty.FlowCacheImpl
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepositoryImpl
import com.aleksekhhin.lovence.sdk.AdaptyInit
import com.aleksekhhin.lovence.sdk.AppsFlyerInit
import com.aleksekhhin.lovence.sdk.SkarbInit
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

/** Third-party SDKs (2026-10-05): Adapty, Skarb, then AppsFlyer (its listener feeds both). Firebase self-initialises. */
val sdkModule = module {
    single { AdaptyInit(androidContext(), get(), get(), get()) }
    single { SkarbInit() }
    single { AppsFlyerInit(get()) }
    single { AdaptyClientImpl() } bind AdaptyClient::class
    single { SubscriptionStateRepositoryImpl(get(), get()) } bind SubscriptionStateRepository::class
    single { FlowCacheImpl(get(), get()) } bind FlowCache::class
}
