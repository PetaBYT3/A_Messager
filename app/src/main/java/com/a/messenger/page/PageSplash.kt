@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.a.messenger.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.a.messenger.action.ActionSignIn
import com.a.messenger.navigation.RoutePage
import com.a.messenger.state.StateSignIn
import com.a.messenger.state.StateSplash
import com.a.messenger.viewmodel.ViewModelSplash
import com.xliiicxiv.tensor.template.generalPadding
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageSplash(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelSplash = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.userAuth) {
        delay(2_500)
        when {
            state.userAuth != null -> {
                backStack.clear()
                backStack.add(RoutePage.PagerMain)
            }
            else -> {
                backStack.clear()
                backStack.add(RoutePage.PageSignIn)
            }
        }
    }

    Scaffold(
        backStack = backStack,
        state = state
    )
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    state: StateSplash,
) {
    Scaffold(
        modifier = Modifier
            .imePadding(),
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Content(
                    backStack = backStack,
                    state = state,
                )
            }
        },
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateSplash
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = generalPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LoadingIndicator()
    }
}