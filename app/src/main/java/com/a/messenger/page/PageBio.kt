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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.a.messenger.action.ActionBio
import com.a.messenger.state.StateBio
import com.a.messenger.template.CustomButton
import com.a.messenger.template.CustomIconButton
import com.a.messenger.template.CustomTextContent
import com.a.messenger.viewmodel.ViewModelBio
import com.a.messenger.template.CustomTextField
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageBio(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelBio = koinViewModel()
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    Scaffold(
        backStack = backStack,
        state = state,
        onAction = onAction,
        snackBarHostState = snackBarHostState
    )

    LaunchedEffect(viewModel.snackBarMessage) {
        viewModel.snackBarMessage.collect { snackBarMessage ->
            snackBarHostState.showSnackbar(
                message = snackBarMessage,
                withDismissAction = true
            )
        }
    }
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    state: StateBio,
    onAction: (ActionBio) -> Unit,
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
    state: StateBio,
    onAction: (ActionBio) -> Unit,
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
        title = { Text(text = "Bio") },
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateBio,
    onAction: (ActionBio) -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(state = scrollState, enabled = true)
            .padding(horizontal = generalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            label = { Text(text = "Bio") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Subtitles,
                    contentDescription = null
                )
            },
            trailingIcon = {
                Text(
                    modifier = Modifier
                        .padding(horizontal = generalPadding),
                    text = "${state.textFieldBio.length}/200"
                )
            },
            singleLine = true,
            value = state.textFieldBio,
            onValueChange = { onAction(ActionBio.TextFieldBio(it)) },
        )
        VerticalSpacer()
        CustomButton(
            modifier = Modifier
                .fillMaxWidth(),
            text = "Save",
            isLoading = state.isButtonSetBioLoading,
            onClick = { onAction(ActionBio.ButtonSetUserBio) }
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
        state = StateBio(),
        onAction = {},
        snackBarHostState = snackBarHostState
    )
}