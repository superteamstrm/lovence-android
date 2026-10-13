package com.aleksekhhin.lovence

import android.content.SharedPreferences
import com.aleksekhhin.lovence.data.AppDatabase
import com.aleksekhhin.lovence.data.dao.LetterDao
import com.aleksekhhin.lovence.data.dao.ReasonDao
import com.aleksekhhin.lovence.data.dao.UrgeDao
import com.aleksekhhin.lovence.data.dao.NoContactLogDao
import com.aleksekhhin.lovence.data.dao.JournalDao
import com.aleksekhhin.lovence.di.appModule
import com.aleksekhhin.lovence.di.dataModule
import com.aleksekhhin.lovence.di.domainModule
import com.aleksekhhin.lovence.di.sdkModule
import com.aleksekhhin.lovence.di.viewModelModule
import org.junit.Test
import org.koin.dsl.module
import org.koin.test.verify.verify

/** The graph check: one flattened module (verifyAll() would false-fail cross-module deps). */
class KoinGraphTest {
    @Test fun `all modules resolve`() {
        module { includes(appModule, dataModule, domainModule, sdkModule, viewModelModule) }
            .verify(extraTypes = listOf(SharedPreferences::class, AppDatabase::class, LetterDao::class, ReasonDao::class, UrgeDao::class, NoContactLogDao::class, JournalDao::class, com.aleksekhhin.lovence.data.dao.CheckInDao::class, com.aleksekhhin.lovence.data.dao.ProgramDao::class, com.aleksekhhin.lovence.data.dao.FindWordsDao::class, java.time.Clock::class, Function0::class, android.content.Context::class, com.aleksekhhin.lovence.domain.adapty.Placement::class, com.google.firebase.analytics.FirebaseAnalytics::class, Boolean::class, com.aleksekhhin.lovence.data.network.ImageEncoder::class, com.google.firebase.auth.FirebaseAuth::class, String::class)) // Function0: the `now`/`firstLaunchAt` lambdas; verify() cannot see lambda params, so viewModel registrations with lambda params must be explicit (see ViewModelModule)
    }
}
