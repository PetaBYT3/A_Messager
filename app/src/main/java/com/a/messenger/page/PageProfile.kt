@file:OptIn(ExperimentalMaterial3Api::class)

package com.a.messenger.page

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.a.messenger.action.ActionProfile
import com.a.messenger.navigation.RoutePage
import com.a.messenger.state.StateProfile
import com.a.messenger.viewmodel.ViewModelProfile
import com.a.messenger.template.CustomButton
import com.a.messenger.template.CustomListBottomSheet
import com.a.messenger.template.CustomTextContent
import com.a.messenger.template.CustomTextTitle
import com.xliiicxiv.tensor.template.HorizontalSpacer
import com.a.messenger.template.SimpleItemList
import com.xliiicxiv.tensor.template.generalPadding
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PageProfile(
    backStack: NavBackStack<NavKey>,
    viewModel: ViewModelProfile = koinViewModel(),
    snackBarHostState: SnackbarHostState
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    val imagePicker = rememberFilePickerLauncher(
        title = "Pick Image For Profile Picture",
        type = FileKitType.Image,
        mode = FileKitMode.Single,
        onResult = { file: PlatformFile? ->
//            onAction(ActionProfile.PickedImage(file))
//            onAction(ActionProfile.BottomSheetChangeProfilePicture)
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitMap: Bitmap? ->
//        onAction(ActionProfile.CapturedImage(bitMap))
//        onAction(ActionProfile.BottomSheetChangeProfilePicture)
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
        onAction = onAction
    )

    if (state.bottomSheetEditProfilePicture) {
        val bottomSheetItemList = listOf(
            SimpleItemList(
                icon = Icons.Rounded.Camera,
                title = "Take a Picture",
                isArrowVisible = false,
                onClick = { cameraLauncher.launch(null) }
            ),
            SimpleItemList(
                icon = Icons.Rounded.Image,
                title = "Browse From Gallery",
                isArrowVisible = false,
                onClick = { imagePicker.launch() }
            ),
            SimpleItemList(
                icon = Icons.Rounded.Delete,
                title = "Delete Profile Picture",
                isArrowVisible = false,
                onClick = {}
            )
        )
        CustomListBottomSheet(
            itemList = bottomSheetItemList,
            onCancel = { onAction(ActionProfile.BottomSheetEditProfilePicture) }
        )
    }
}

@Composable
private fun Scaffold(
    backStack: NavBackStack<NavKey>,
    state: StateProfile,
    onAction: (ActionProfile) -> Unit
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
    state: StateProfile,
    onAction: (ActionProfile) -> Unit
) {
    LargeTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        title = { Text(text = "Profile") },
        actions = {
        },
        scrollBehavior = scrollBehavior
    )
}

@Composable
private fun Content(
    backStack: NavBackStack<NavKey>,
    state: StateProfile,
    onAction: (ActionProfile) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(state = scrollState, enabled = true)
            .padding(horizontal = generalPadding),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(125.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black)
                    .clickable(
                        onClick = { onAction(ActionProfile.BottomSheetEditProfilePicture) }
                    ),
            ) {}
            HorizontalSpacer()
            Column() {
                CustomTextTitle(text = state.currentUserData?.userDisplay ?: "Unknown")
                CustomTextContent(text = state.currentUserData?.userName ?: "Unknown")
            }
            Spacer(modifier = Modifier.weight(1f))
            CustomButton(
                text = "Edit",
                isLoading = false,
                onClick = { backStack.add(RoutePage.PageEditProfile) }
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
    val backStack = rememberNavBackStack()

    Scaffold(
        backStack = backStack,
        state = StateProfile(),
        onAction = {}
    )
}