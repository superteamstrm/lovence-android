package com.aleksekhhin.lovence.modules.stub

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.modules.shell.PlaceholderScreen
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.NavLeading
import org.koin.compose.koinInject

/** Screens not yet laid out in the UI-first pass land here; each gets replaced by its real screen in a later batch. */
@Composable
fun StubScreen(titleRes: Int, nav: NavigationManager = koinInject()) =
    Box(Modifier.fillMaxSize()) { PlaceholderScreen(titleRes, R.string.stub_line, NavLeading.Back, nav::goBack) }
