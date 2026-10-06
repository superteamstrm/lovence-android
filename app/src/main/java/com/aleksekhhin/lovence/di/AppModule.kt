package com.aleksekhhin.lovence.di

import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.NavigationManagerImpl
import com.aleksekhhin.lovence.service.notifications.NudgeNotifier
import com.aleksekhhin.lovence.service.notifications.NudgeScheduler
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    single { NavigationManagerImpl() } bind NavigationManager::class
    single { NudgeNotifier(androidContext()) }
    single { NudgeScheduler(androidContext()) }
}
