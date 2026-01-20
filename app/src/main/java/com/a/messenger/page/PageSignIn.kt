@file:OptIn(ExperimentalMaterial3Api::class)

package com.a.messenger.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.a.messenger.action.ActionSignIn
import com.a.messenger.navigation.RoutePage
import com.a.messenger.state.StateSignIn
import com.a.messenger.viewmodel.ViewModelSignIn
import com.xliiicxiv.tensor.template.CustomButton
import com.xliiicxiv.tensor.template.CustomOutlinedButton
import com.xliiicxiv.tensor.template.CustomTextField
import com.xliiicxiv.tensor.template.CustomTextFieldPassword
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageSignIn(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelSignIn = koinViewModel()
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
    state: StateSignIn,
    onAction: (ActionSignIn) -> Unit,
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
    state: StateSignIn,
    onAction: (ActionSignIn) -> Unit
) {
    LargeTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        title = { Text(text = "Sign In") },
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateSignIn,
    onAction: (ActionSignIn) -> Unit
) {
    val context = LocalContext.current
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
            onValueChange = { onAction(ActionSignIn.TextFieldEmail(it)) }
        )
        VerticalSpacer()
        CustomTextFieldPassword(
            label = "Password",
            value = state.textFieldPassword,
            onValueChange = { onAction(ActionSignIn.TextFieldPassword(it)) }
        )
        VerticalSpacer()
        CustomButton(
            text = "Sign In",
            isLoading = state.isButtonSignInLoading,
            onClick = { onAction(ActionSignIn.ButtonSignIn) }
        )
        VerticalSpacer()
        CustomOutlinedButton(
            text = "Forget Password",
            isLoading = false,
            onClick = {  },
        )
        VerticalSpacer()
        CustomOutlinedButton(
            text = "Sign Up",
            isLoading = false,
            onClick = { backStack.add(RoutePage.PageSignUp) },
        )
        VerticalSpacer()
        CustomOutlinedButton(
            text = "Continue With Google",
            isLoading = false,
            onClick = {  }
        )
        VerticalSpacer()
        CustomOutlinedButton(
            text = "Continue With Facebook",
            isLoading = false,
            onClick = { backStack.add(RoutePage.PageUserName) }
        )
//        val geminiComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.gemini_ai))
//        val geminiProgress by animateLottieCompositionAsState(
//            composition = geminiComposition,
//            iterations = LottieConstants.IterateForever
//        )
//        LottieAnimation(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(100.dp),
//            composition = geminiComposition,
//            progress = { geminiProgress }
//        )
    }
}