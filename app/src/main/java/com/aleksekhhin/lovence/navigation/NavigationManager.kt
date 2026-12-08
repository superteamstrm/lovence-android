package com.aleksekhhin.lovence.navigation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface NavigationCommand {
    data class Navigate(val route: Any) : NavigationCommand
    data object Back : NavigationCommand
    /** Leave SOS / Welcome → tabs, clearing everything above. */
    data object PopToShell : NavigationCommand
    /** Enter SOS fresh on Pause, dropping any earlier SOS state. */
    data object RestartSos : NavigationCommand
    /** Leave the splash: go to [route] and drop everything behind, so Back cannot return to a loader. */
    data class Replace(val route: Any) : NavigationCommand
}

interface NavigationManager {
    val commands: Flow<NavigationCommand>
    fun navigate(route: Any)
    fun goBack()
    fun popToShell()
    fun restartSos()
    fun replace(route: Any)
}

/** A channel, not a SharedFlow: every command is delivered exactly once, in order. */
class NavigationManagerImpl : NavigationManager {
    private val channel = Channel<NavigationCommand>(Channel.BUFFERED)
    override val commands = channel.receiveAsFlow()
    override fun navigate(route: Any) { channel.trySend(NavigationCommand.Navigate(route)) }
    override fun goBack() { channel.trySend(NavigationCommand.Back) }
    override fun popToShell() { channel.trySend(NavigationCommand.PopToShell) }
    override fun restartSos() { channel.trySend(NavigationCommand.RestartSos) }
    override fun replace(route: Any) { channel.trySend(NavigationCommand.Replace(route)) }
}
