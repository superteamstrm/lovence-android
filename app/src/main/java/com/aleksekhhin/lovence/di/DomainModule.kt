package com.aleksekhhin.lovence.di

import com.aleksekhhin.lovence.domain.ai.CoachService
import com.aleksekhhin.lovence.domain.ai.GeminiCoachService
import com.aleksekhhin.lovence.domain.ai.ReflectionService
import com.aleksekhhin.lovence.domain.ai.StubReflectionService
import com.aleksekhhin.lovence.domain.checkin.CheckInRepository
import com.aleksekhhin.lovence.domain.checkin.CheckInRepositoryImpl
import com.aleksekhhin.lovence.domain.clarity.ClaritySession
import com.aleksekhhin.lovence.domain.clarity.ClarityProgress
import com.aleksekhhin.lovence.domain.clarity.ClarityProgressImpl
import com.aleksekhhin.lovence.domain.programs.ProgramsRepository
import com.aleksekhhin.lovence.domain.programs.ProgramsRepositoryImpl
import com.aleksekhhin.lovence.domain.data.DataActions
import com.aleksekhhin.lovence.domain.data.DataActionsImpl
import com.aleksekhhin.lovence.domain.journal.JournalRepository
import com.aleksekhhin.lovence.domain.journal.JournalRepositoryImpl
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepositoryImpl
import com.aleksekhhin.lovence.domain.sos.ReasonsRepository
import com.aleksekhhin.lovence.domain.sos.ReasonsRepositoryImpl
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepositoryImpl
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import com.aleksekhhin.lovence.domain.sos.UrgesRepositoryImpl
import com.aleksekhhin.lovence.domain.stats.SosStatsRepository
import com.aleksekhhin.lovence.domain.stats.SosStatsRepositoryImpl
import org.koin.dsl.bind
import org.koin.dsl.module

val domainModule = module {
    single { UnsentLettersRepositoryImpl(get()) } bind UnsentLettersRepository::class
    single { ReasonsRepositoryImpl(get()) } bind ReasonsRepository::class
    single { UrgesRepositoryImpl(get()) } bind UrgesRepository::class
    single { SosStatsRepositoryImpl(get(), get()) } bind SosStatsRepository::class
    single { StubReflectionService() } bind ReflectionService::class   // SOS "how it would go" is scripted on iOS too
    single { GeminiCoachService(get()) } bind CoachService::class
    single { com.aleksekhhin.lovence.domain.palm.PalmServiceImpl(get(), get()) } bind com.aleksekhhin.lovence.domain.palm.PalmService::class
    single { com.aleksekhhin.lovence.domain.findwords.FindWordsServiceImpl(get(), get()) } bind com.aleksekhhin.lovence.domain.findwords.FindWordsService::class
    single { com.aleksekhhin.lovence.domain.findwords.FindWordsRepositoryImpl(get()) } bind com.aleksekhhin.lovence.domain.findwords.FindWordsRepository::class
    single { NoContactRepositoryImpl(get(), get(), get()) } bind NoContactRepository::class
    single { JournalRepositoryImpl(get()) } bind JournalRepository::class
    single { ClaritySession() }
    single { com.aleksekhhin.lovence.domain.profile.ProfileRepositoryImpl(get()) } bind com.aleksekhhin.lovence.domain.profile.ProfileRepository::class
    single { ClarityProgressImpl(get()) } bind ClarityProgress::class
    single { ProgramsRepositoryImpl(get()) } bind ProgramsRepository::class
    single { CheckInRepositoryImpl(get()) } bind CheckInRepository::class
    single { com.aleksekhhin.lovence.domain.patterns.PatternsReportBuilder(get(), get(), get(), get(), get()) }
    single { com.aleksekhhin.lovence.domain.portrait.PortraitSketchServiceImpl(get()) } bind com.aleksekhhin.lovence.domain.portrait.PortraitSketchService::class
    single { DataActionsImpl(get(), get(), get(), get(), get(), get(), get()) } bind DataActions::class
}
