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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import coil3.compose.AsyncImage
import com.a.messenger.action.ActionMessageRoom
import com.a.messenger.extension.toTimeString
import com.a.messenger.navigation.RoutePage
import com.a.messenger.repository.ResponseMessage
import com.a.messenger.state.StateMessageRoom
import com.a.messenger.viewmodel.ViewModelMessageRoom
import com.a.messenger.template.CustomIconButton
import com.a.messenger.template.CustomTextContent
import com.a.messenger.template.CustomTextTitle
import com.xliiicxiv.tensor.template.HorizontalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import org.koin.compose.viewmodel.koinViewModel
import kotlin.io.encoding.Base64

@Composable
fun PageMessageRoom(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelMessageRoom = koinViewModel(),
    snackBarHostState: SnackbarHostState
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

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
        onAction = onAction
    )
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    state: StateMessageRoom,
    onAction: (ActionMessageRoom) -> Unit
) {
    val scrollBehaviour = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        state = rememberTopAppBarState()
    )

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehaviour.nestedScrollConnection)
            .imePadding(),
        contentWindowInsets = WindowInsets(bottom = 0.dp),
        topBar = {
            TopBar(
                scrollBehavior = scrollBehaviour,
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
        }
    )
}

@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    backStack: NavBackStack<NavKey>,
    state: StateMessageRoom,
    onAction: (ActionMessageRoom) -> Unit
) {
    LargeTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        title = { Text(text = "Message") },
        actions = {
            CustomIconButton(
                icon = Icons.Rounded.Search,
                onClick = { backStack.add(RoutePage.PageSearchUser) }
            )
        },
        scrollBehavior = scrollBehavior
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateMessageRoom,
    onAction: (ActionMessageRoom) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = generalPadding)
    ) {
        when (state.messageRoomResponse) {
            is ResponseMessage.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(generalPadding)),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    items(
                        items = state.messageRoomResponse.messageRoomList,
                    ) { messageRoomList ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            onClick = {
                                backStack.add(
                                    RoutePage.PageMessageBubble(
                                        messageRoomId = messageRoomList.messageRoomId!!,
                                        messageRoomSenderId = messageRoomList.messageRoomSender?.userId!!
                                    )
                                )
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(50))
                                ) {
                                    val stringProfilePicture = messageRoomList.messageRoomSender?.userProfilePicture
                                    val modelProfilePicture = remember(stringProfilePicture) {
                                        when {
                                            !stringProfilePicture.isNullOrBlank() -> {
                                                Base64.decode(stringProfilePicture)
                                            }
                                            else -> null
                                        }
                                    }
                                    AsyncImage(
                                        modifier = Modifier.fillMaxSize(),
                                        model = modelProfilePicture,
                                        contentDescription = null,
                                        error = rememberVectorPainter(Icons.Rounded.Person)
                                    )
                                }
                                HorizontalSpacer()
                                Column() {
                                    CustomTextTitle(
                                        text = messageRoomList.messageRoomSender?.userDisplay ?: "Unknown",
                                        isSingleLine = true
                                    )
                                    CustomTextContent(
                                        text = messageRoomList.messageRoomText ?: "",
                                        isSingleLine = true
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                CustomTextContent(
                                    text = messageRoomList.messageRoomTimeStamp?.toTimeString() ?: "",
                                    isSingleLine = true
                                )
                            }
                        }
                    }
                }
            }
            is ResponseMessage.Failed -> {
                CustomTextTitle(
                    modifier = Modifier.align(Alignment.Center),
                    text = state.messageRoomResponse.failedMessage,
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

