package com.aleksekhhin.lovence

import app.cash.turbine.test
import com.aleksekhhin.lovence.navigation.NavigationCommand
import com.aleksekhhin.lovence.navigation.NavigationManagerImpl
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationManagerTest {
    @Test fun `every command is delivered once, in order`() = runTest {
        val nav = NavigationManagerImpl()
        nav.navigate(Route.Sos); nav.goBack(); nav.popToShell()
        nav.commands.test {
            assertEquals(NavigationCommand.Navigate(Route.Sos), awaitItem())
            assertEquals(NavigationCommand.Back, awaitItem())
            assertEquals(NavigationCommand.PopToShell, awaitItem())
        }
    }
}
