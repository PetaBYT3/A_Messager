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
import androidx.compose.material.icons.rounded.AlternateEmail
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
import com.a.messenger.action.ActionUserName
import com.a.messenger.state.StateUserName
import com.a.messenger.viewmodel.ViewModelUserName
import com.a.messenger.template.CustomButton
import com.a.messenger.template.CustomIconButton
import com.xliiicxiv.tensor.template.CustomTextField
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageUserName(
    isOnSetup: Boolean,
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelUserName = koinViewModel()
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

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
        isOnSetup = isOnSetup,
        backStack = backStack,
        state = state,
        onAction = onAction,
        snackBarHostState = snackBarHostState
    )
}

@Composable
private fun Scaffold(
    isOnSetup: Boolean,
    backStack: NavBackStack<NavKey>,
    state: StateUserName,
    onAction: (ActionUserName) -> Unit,
    snackBarHostState: SnackbarHostState
) {
    Scaffold(
        modifier = Modifier
            .imePadding(),
        topBar = {
            TopBar(
                isOnSetup = isOnSetup,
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
    isOnSetup: Boolean,
    backStack: NavBackStack<NavKey>,
    state: StateUserName,
    onAction: (ActionUserName) -> Unit,
) {
    LargeTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
            if (!isOnSetup) {
                CustomIconButton(
                    icon = Icons.Rounded.ArrowBack,
                    onClick = { backStack.removeAt(backStack.lastIndex) }
                )
            }
        },
        title = { Text(text = "User Name") },
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateUserName,
    onAction: (ActionUserName) -> Unit,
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
            label = "User Name",
            leadingIcon = Icons.Rounded.AlternateEmail,
            value = state.textFieldUserName,
            onValueChange = { onAction(ActionUserName.TextFieldUserName(it)) }
        )
        VerticalSpacer()
        CustomButton(
            modifier = Modifier
                .fillMaxWidth(),
            text = "Save",
            isLoading = state.isButtonSetUserNameLoading,
            onClick = { onAction(ActionUserName.ButtonSetUserName) }
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
    val backStack = rememberNavBackStack()
    val snackBarHostState = remember { SnackbarHostState() }

    Scaffold(
        isOnSetup = true,
        backStack = backStack,
        state = StateUserName(),
        onAction = {},
        snackBarHostState = snackBarHostState
    )
}