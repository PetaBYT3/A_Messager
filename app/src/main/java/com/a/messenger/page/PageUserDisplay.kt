@file:OptIn(ExperimentalMaterial3Api::class)

package com.a.messenger.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.a.messenger.action.ActionUserDisplay
import com.a.messenger.action.ActionUserName
import com.a.messenger.state.StateUserDisplay
import com.a.messenger.viewmodel.ViewModelUserDisplay
import com.a.messenger.template.CustomButton
import com.a.messenger.template.CustomIconButton
import com.a.messenger.template.CustomTextField
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageUserDisplay(
    isOnSetup: Boolean,
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelUserDisplay = koinViewModel()
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(isOnSetup) {
        onAction(ActionUserDisplay.GetInitialState(isOnSetup))
    }

    LaunchedEffect(viewModel.navigate) {
        if (isOnSetup) {
            viewModel.navigate.collect { routePage ->
                backStack.clear()
                backStack.add(routePage)
            }
        }
    }

    LaunchedEffect(viewModel.snackBarMessage) {
        viewModel.snackBarMessage.collect { snackBarMessage ->
            snackBarHostState.showSnackbar(
                message = snackBarMessage,
                withDismissAction = true
            )
        }
    }

    Scaffold(
        backStack = backStack,
        state = state,
        onAction = onAction,
        snackBarHostState = snackBarHostState
    )
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    state: StateUserDisplay,
    onAction: (ActionUserDisplay) -> Unit,
    snackBarHostState: SnackbarHostState
) {
    Scaffold(
        modifier = Modifier
            .imePadding(),
        topBar = {
            TopBar(
                backStack = backStack,
                state = state,
                onAction = onAction
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Content(
                    backStack = backStack,
                    state = state,
                    onAction = onAction
                )
            }
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    )
}

@Composable
private fun TopBar(
    backStack: NavBackStack<NavKey>,
    state: StateUserDisplay,
    onAction: (ActionUserDisplay) -> Unit,
) {
    LargeTopAppBar(
        navigationIcon = {
            CustomIconButton(
                icon = Icons.Rounded.ArrowBack,
                onClick = { backStack.removeAt(backStack.lastIndex) }
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        title = { Text(text = "Display Name") },
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateUserDisplay,
    onAction: (ActionUserDisplay) -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(state = scrollState, enabled = true)
            .padding(horizontal = generalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CustomTextField(
            label = "Display Name",
            leadingIcon = Icons.Rounded.Abc,
            value = state.textFieldUserDisplay,
            onValueChange = { onAction(ActionUserDisplay.TextFieldUserDisplay(it)) }
        )
        VerticalSpacer()
        CustomButton(
            modifier = Modifier
                .fillMaxWidth(),
            text = "Save",
            isLoading = state.isButtonSetUserDisplayLoading,
            onClick = { onAction(ActionUserDisplay.ButtonSetUserDisplay) }
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
    val backStack = rememberNavBackStack()
    val snackBarHostState = remember { SnackbarHostState() }

    Scaffold(
        backStack = backStack,
        state = StateUserDisplay(),
        onAction = {},
        snackBarHostState = snackBarHostState
    )
}