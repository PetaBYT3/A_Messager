@file:OptIn(ExperimentalMaterial3Api::class)

package com.a.messenger.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AppRegistration
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.a.messenger.action.ActionSignUp
import com.a.messenger.state.StateSignUp
import com.a.messenger.viewmodel.ViewModelSignUp
import com.xliiicxiv.tensor.template.CustomButton
import com.xliiicxiv.tensor.template.CustomIconButton
import com.xliiicxiv.tensor.template.CustomTextField
import com.xliiicxiv.tensor.template.CustomTextFieldPassword
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageSignUp(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelSignUp = koinViewModel()
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(viewModel.navigate) {
        viewModel.navigate.collect { routePage ->
            backStack.clear()
            backStack.add(routePage)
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
    state: StateSignUp,
    onAction: (ActionSignUp) -> Unit,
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
    state: StateSignUp,
    onAction: (ActionSignUp) -> Unit
) {
    LargeTopAppBar(
        navigationIcon = {
            CustomIconButton(
                icon = Icons.Rounded.ArrowBack,
                onClick = { backStack.removeAt(backStack.lastIndex) }
            )
        },
        title = { Text(text = "Sign Up") },
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateSignUp,
    onAction: (ActionSignUp) -> Unit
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
            label = "E-Mail",
            leadingIcon = Icons.Rounded.Mail,
            value = state.textFieldEmail,
            onValueChange = { onAction(ActionSignUp.TextFieldEmail(it)) }
        )
        VerticalSpacer()
        CustomTextFieldPassword(
            label = "Password",
            value = state.textFieldPassword,
            onValueChange = { onAction(ActionSignUp.TextFieldPassword(it)) }
        )
        VerticalSpacer()
        CustomTextFieldPassword(
            label = "Retype Password",
            value = state.textFieldRetypePassword,
            onValueChange = { onAction(ActionSignUp.TextFieldRetypePassword(it)) }
        )
        VerticalSpacer()
        CustomButton(
            text = "Sign Up",
            isLoading = state.isButtonSignUpLoading,
            onClick = { onAction(ActionSignUp.ButtonSignUp) }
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
        state = StateSignUp(),
        onAction = {},
        snackBarHostState = snackBarHostState
    )
}