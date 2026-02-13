@file:OptIn(ExperimentalMaterial3Api::class)

package com.a.messenger.page

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import coil3.compose.AsyncImage
import com.a.messenger.action.ActionProfile
import com.a.messenger.navigation.RoutePage
import com.a.messenger.repository.DataClassUser
import com.a.messenger.state.StateProfile
import com.a.messenger.template.CustomConfirmationBottomSheet
import com.a.messenger.template.CustomItemList
import com.a.messenger.template.CustomListBottomSheet
import com.a.messenger.template.CustomTextContent
import com.a.messenger.template.CustomTextTitle
import com.a.messenger.template.SimpleItemList
import com.a.messenger.viewmodel.ViewModelProfile
import com.xliiicxiv.tensor.template.HorizontalSpacer
import com.xliiicxiv.tensor.template.ImageCropDialog
import com.xliiicxiv.tensor.template.VerticalSpacer
import com.xliiicxiv.tensor.template.generalPadding
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import org.koin.compose.viewmodel.koinViewModel
import kotlin.io.encoding.Base64

@Composable
fun PageProfile(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelProfile = koinViewModel(),
    snackBarHostState: SnackbarHostState
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitMap: Bitmap? ->
        onAction(ActionProfile.CapturedImage(bitMap))
    }

    val imagePicker = rememberFilePickerLauncher(
        title = "Pick Image For Profile Picture",
        type = FileKitType.Image,
        mode = FileKitMode.Single,
        onResult = { file: PlatformFile? ->
            onAction(ActionProfile.PickedImage(file))
        }
    )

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

    when {
        state.bottomSheetEditProfilePicture -> {
            val itemList = listOf(
                SimpleItemList(
                    icon = Icons.Rounded.CameraAlt,
                    title = "Camera",
                    isArrowVisible = false,
                    onClick = { cameraLauncher.launch(null) }
                ),
                SimpleItemList(
                    icon = Icons.Rounded.Image,
                    title = "Gallery",
                    isArrowVisible = false,
                    onClick = { imagePicker.launch() }
                ),
                SimpleItemList(
                    icon = Icons.Rounded.Delete,
                    title = "Delete",
                    isArrowVisible = false,
                    onClick = { onAction(ActionProfile.BottomSheetDeleteProfilePicture) }
                ),
            )
            CustomListBottomSheet(
                itemList = itemList,
                onCancel = { onAction(ActionProfile.BottomSheetEditProfilePicture) }
            )
        }
        state.bottomSheetDeleteProfilePicture -> {
            CustomConfirmationBottomSheet(
                icon = Icons.Rounded.Delete,
                message = "Are you sure you want to delete the profile picture ?",
                onConfirm = {},
                onCancel = { onAction(ActionProfile.BottomSheetDeleteProfilePicture) }
            )
        }
        state.chosenImage != null -> {
            ImageCropDialog(
                imageBitmap = state.chosenImage!!,
                onConfirm = { onAction(ActionProfile.SetProfilePicture(it)) },
                onCancel = { onAction(ActionProfile.OnCropImageCancel) }
            )
        }
    }
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    state: StateProfile,
    onAction: (ActionProfile) -> Unit,
    snackBarHostState: SnackbarHostState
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
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    )
}

@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    backStack: NavBackStack<NavKey>,
    state: StateProfile,
    onAction: (ActionProfile) -> Unit,
) {
    LargeTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        title = { Text(text = "Edit Profile") },
        scrollBehavior = scrollBehavior
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateProfile,
    onAction: (ActionProfile) -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = generalPadding)
            .verticalScroll(state = scrollState, enabled = true),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .size(125.dp)
                    .clip(RoundedCornerShape(50))
            ) {
                val stringProfilePicture = state.currentUserData?.userProfilePicture
                val modelProfilePicture = remember(stringProfilePicture) {
                    when {
                        !stringProfilePicture.isNullOrBlank() -> {
                            Base64.decode(stringProfilePicture)
                        }
                        else -> null
                    }
                }
                AsyncImage(
                    modifier = Modifier
                        .fillMaxSize(),
                    model = modelProfilePicture,
                    contentDescription = null,
                    error = rememberVectorPainter(Icons.Rounded.Person)
                )
            }
            HorizontalSpacer()
            Card(
                onClick = { onAction(ActionProfile.BottomSheetEditProfilePicture) }
            ) {
                Icon(
                    modifier = Modifier
                        .padding(generalPadding),
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null
                )
            }
        }
        VerticalSpacer()
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(generalPadding))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = MaterialTheme.shapes.small,
                onClick = {  }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(generalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomTextTitle(
                        text = "Followers",
                        isSingleLine = true
                    )
                    CustomTextContent(
                        text = state.currentUserData?.userFollowing?.size.toString(),
                        isSingleLine = true
                    )
                }
            }
            Spacer(modifier = Modifier.width(2.5.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = MaterialTheme.shapes.small,
                onClick = {  }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(generalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomTextTitle(
                        text = "Following",
                        isSingleLine = true
                    )
                    CustomTextContent(
                        text = state.currentUserData?.userFollowing?.size.toString(),
                        isSingleLine = true
                    )
                }
            }
        }
        VerticalSpacer()
        val simpleItemList = listOf(
            SimpleItemList(
                icon = Icons.Rounded.AlternateEmail,
                title = state.currentUserData?.userName ?: "Unknown",
                isArrowVisible = true,
                onClick = { backStack.add(RoutePage.PageUserName(false)) }
            ),
            SimpleItemList(
                icon = Icons.Rounded.Abc,
                title = state.currentUserData?.userDisplay ?: "Unknown",
                isArrowVisible = true,
                onClick = { backStack.add(RoutePage.PageUserDisplay(false)) }
            ),
            SimpleItemList(
                icon = Icons.Rounded.Subtitles,
                title = state.currentUserData?.userBio ?: "No bio yet.",
                isArrowVisible = true,
                onClick = { backStack.add(RoutePage.PageBio) }
            ),
        )
        CustomItemList(itemList = simpleItemList)
    }
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
    val backStack = rememberNavBackStack()
    val snackBarHostState = remember { SnackbarHostState() }

    Scaffold(
        backStack = backStack,
        state = StateProfile(),
        onAction = {},
        snackBarHostState = snackBarHostState
    )
}