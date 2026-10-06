package com.aleksekhhin.lovence.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

/** Calm ease-out, no springs (tokens.css). Breath curve is for the breathing rings only. */
object AppMotion {
    val ease = CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f)
    val outQuart = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)
    val breath = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
    const val FAST = 150
    const val STANDARD = 240
    const val SLOW = 320
    const val BREATH = 4000
    fun <T> fast(): TweenSpec<T> = tween(FAST, easing = ease)
    fun <T> standard(): TweenSpec<T> = tween(STANDARD, easing = ease)
    fun <T> slow(): TweenSpec<T> = tween(SLOW, easing = ease)
    fun <T> breathSpec(delay: Int = 0): TweenSpec<T> = tween(BREATH, delayMillis = delay, easing = breath)
}
