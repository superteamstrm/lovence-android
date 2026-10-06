package com.aleksekhhin.lovence.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry
import com.aleksekhhin.lovence.ui.theme.AppMotion

private const val D = AppMotion.STANDARD
private typealias Enter = AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition
private typealias Exit = AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition

val enterSlide: Enter = { slideInHorizontally(tween(D, easing = AppMotion.ease)) { it / 4 } + fadeIn(tween(D)) }
val exitSlide: Exit = { slideOutHorizontally(tween(D, easing = AppMotion.ease)) { -it / 4 } + fadeOut(tween(D)) }
val popEnterSlide: Enter = { slideInHorizontally(tween(D, easing = AppMotion.ease)) { -it / 4 } + fadeIn(tween(D)) }
val popExitSlide: Exit = { slideOutHorizontally(tween(D, easing = AppMotion.ease)) { it / 4 } + fadeOut(tween(D)) }
val enterUp: Enter = { slideInVertically(tween(AppMotion.SLOW, easing = AppMotion.ease)) { it / 6 } + fadeIn(tween(AppMotion.SLOW)) }
val exitDown: Exit = { slideOutVertically(tween(AppMotion.SLOW, easing = AppMotion.ease)) { it / 6 } + fadeOut(tween(AppMotion.SLOW)) }
val fadeEnter: Enter = { fadeIn(tween(D)) }
val fadeExit: Exit = { fadeOut(tween(D)) }
