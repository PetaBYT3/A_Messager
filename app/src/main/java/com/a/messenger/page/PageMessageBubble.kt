@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.a.messenger.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.a.messenger.action.ActionMessageBubble
import com.a.messenger.extension.toTimeString
import com.a.messenger.repository.ResponseMessage
import com.a.messenger.state.StateMessageBubble
import com.a.messenger.template.CustomIconButton
import com.a.messenger.viewmodel.ViewModelMessageBubble
import com.a.messenger.template.CustomTextField
import com.a.messenger.template.CustomTextTitle
import com.xliiicxiv.tensor.template.HorizontalSpacer
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageMessageBubble(
    messageRoomId: String,
    messageRoomSenderId: String,
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelMessageBubble = koinViewModel()
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(messageRoomId, messageRoomSenderId) {
        onAction(ActionMessageBubble.GetInitialDataId(
            messageRoomId = messageRoomId,
            messageRoomSenderId = messageRoomSenderId
        ))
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
    state: StateMessageBubble,
    onAction: (ActionMessageBubble) -> Unit,
    snackBarHostState: SnackbarHostState
) {
    Scaffold(
        modifier = Modifier
            .imePadding(),
        contentWindowInsets = WindowInsets(bottom = 0.dp),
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
        bottomBar = {
            BottomBar(
                state = state,
                onAction = onAction
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    )
}

@Composable
private fun TopBar(
    backStack: NavBackStack<NavKey>,
    state: StateMessageBubble,
    onAction: (ActionMessageBubble) -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
            CustomIconButton(
                icon = Icons.Rounded.ArrowBack,
                onClick = { backStack.removeAt(backStack.lastIndex) }
            )
        },
        title = { Text(text = state.messageRoomSenderData?.userDisplay ?: "Unknown") },
        actions = {
            state.isMessageRoomSenderFollowed?.let { isFollowed ->
                Button(
                    onClick = { onAction(ActionMessageBubble.ButtonFollow) }
                ) {
                    Text(text = if (isFollowed) "Unfollow" else "Follow")
                }
            }
        }
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateMessageBubble,
    onAction: (ActionMessageBubble) -> Unit
) {
    val lazyListState = rememberLazyListState()

    LaunchedEffect(state.messageBubbleList) {
        if (state.messageBubbleList.isNotEmpty()) {
            lazyListState.animateScrollToItem(state.messageBubbleList.lastIndex)
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = generalPadding)
    ) {
        when (state.messageBubbleResponse) {
            is ResponseMessage.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    state = lazyListState,
                    verticalArrangement = Arrangement.spacedBy(generalPadding)
                ) {
                    items(
                        items = state.messageBubbleResponse.messageBubbleList
                    ) { messageBubble ->
                        when {
                            messageBubble.messageBubbleOwner == state.currentUserId -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Spacer(modifier = Modifier.fillMaxWidth(0.25f))
                                    Column(
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Card() {
                                            Column(
                                                modifier = Modifier.padding(generalPadding),
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                CustomTextTitle(
                                                    text = messageBubble.messageBubbleText ?: "Message Has Been Deleted",
                                                    isSingleLine = true
                                                )
                                            }
                                        }
                                        Text(
                                            modifier = Modifier.padding(top = 5.dp),
                                            text = messageBubble.messageBubbleTimeStamp?.toTimeString() ?: "Invalid Time",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                            messageBubble.messageBubbleOwner != state.currentUserId -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Card() {
                                            Column(
                                                modifier = Modifier.padding(generalPadding),
                                                horizontalAlignment = Alignment.Start
                                            ) {
                                                CustomTextTitle(
                                                    text = messageBubble.messageBubbleText ?: "Message Has Been Deleted",
                                                    isSingleLine = true
                                                )
                                            }
                                        }
                                        Text(
                                            modifier = Modifier.padding(top = 5.dp),
                                            text = messageBubble.messageBubbleTimeStamp?.toTimeString() ?: "Invalid Time",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.fillMaxWidth(0.25f))
                                }
                            }
                        }
                    }
                }
            }
            is ResponseMessage.Failed -> {
                CustomTextTitle(
                    modifier = Modifier.align(Alignment.Center),
                    text = state.messageBubbleResponse.failedMessage,
                    isSingleLine = true
                )
            }
            null -> {
                LoadingIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    state: StateMessageBubble,
    onAction: (ActionMessageBubble) -> Unit
) {
    val imagePicker = rememberFilePickerLauncher(
        title = "Pick Image For Profile Picture",
        type = FileKitType.Image,
        mode = FileKitMode.Single,
        onResult = { file: PlatformFile? ->

        }
    )

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(
            topStart = generalPadding,
            topEnd = generalPadding
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalPadding)
        ) {

            CustomTextField(
                modifier = Modifier
                    .fillMaxWidth(),
                label = "Message",
                leadingIcon = Icons.Rounded.Message,
                value = state.textFieldMessageText,
                onValueChange = { onAction(ActionMessageBubble.TextFieldMessageBubbleText(it)) }
            )
            VerticalSpacer()
            Row() {
                Spacer(modifier = Modifier.weight(1f))
                CustomIconButton(
                    icon = Icons.Rounded.Image,
                    onClick = { imagePicker.launch() }
                )
                HorizontalSpacer()
                CustomIconButton(
                    icon = Icons.Rounded.Send,
                    onClick = { onAction(ActionMessageBubble.ButtonSendMessageBubble) }
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun Preview() {

    val snackBarHostState = remember { SnackbarHostState() }
    val backStack = rememberNavBackStack()

    Scaffold(
        backStack = backStack,
        state = StateMessageBubble(),
        onAction = {},
        snackBarHostState = snackBarHostState
    )
}