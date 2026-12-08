package com.aleksekhhin.lovence.di

import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.modules.sos.letters.LettersViewModel
import com.aleksekhhin.lovence.modules.sos.pause.PauseViewModel
import com.aleksekhhin.lovence.modules.sos.reasons.ReasonsViewModel
import com.aleksekhhin.lovence.modules.sos.simulator.SimulatorViewModel
import com.aleksekhhin.lovence.modules.signin.SignInViewModel
import com.aleksekhhin.lovence.modules.welcome.WelcomeViewModel
import com.aleksekhhin.lovence.modules.onboarding.OnboardingViewModel
import com.aleksekhhin.lovence.modules.palm.LovePalmViewModel
import com.aleksekhhin.lovence.modules.splash.SplashViewModel
import com.aleksekhhin.lovence.modules.portrait.PortraitViewModel
import com.aleksekhhin.lovence.modules.findwords.FindWordsViewModel
import com.aleksekhhin.lovence.modules.nocontact.NoContactViewModel
import com.aleksekhhin.lovence.modules.shell.TabsViewModel
import com.aleksekhhin.lovence.modules.journal.JournalViewModel
import com.aleksekhhin.lovence.modules.programs.ProgramsViewModel
import com.aleksekhhin.lovence.modules.flow.FlowViewModel
import com.aleksekhhin.lovence.domain.adapty.Placement
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::WelcomeViewModel)
    viewModelOf(::SignInViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::SplashViewModel)
    viewModelOf(::LovePalmViewModel)
    viewModelOf(::PortraitViewModel)
    viewModelOf(::FindWordsViewModel)
    viewModelOf(::NoContactViewModel)
    viewModelOf(::TabsViewModel)
    viewModelOf(::JournalViewModel)
    viewModelOf(::ProgramsViewModel)
    viewModel { (kind: String) -> com.aleksekhhin.lovence.modules.courses.CoursesListViewModel(kind, get(), get(), get()) }
    // explicit: the constructor has a `now` default that viewModelOf would try to resolve from Koin
    viewModel { SosFlowViewModel(prefs = get(), letters = get(), urges = get(), nav = get()) }
    viewModelOf(::PauseViewModel)
    viewModelOf(::LettersViewModel)
    viewModelOf(::SimulatorViewModel)
    viewModelOf(::ReasonsViewModel)
    // runtime param: which Adapty placement the screen renders
    viewModel { (placement: Placement, afterOnboarding: Boolean) -> FlowViewModel(placement, afterOnboarding, get(), get(), get(), get(), get(), get()) }
}
