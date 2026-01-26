package com.a.messenger.action

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import io.github.vinceglb.filekit.PlatformFile

sealed interface ActionProfile {
    data object BottomSheetEditProfilePicture: ActionProfile
    data object BottomSheetDeleteProfilePicture: ActionProfile
    data class CapturedImage(val capturedImage: Bitmap?): ActionProfile
    data class PickedImage(val pickedImage: PlatformFile?): ActionProfile
    data object OnCropImageCancel: ActionProfile
    data class SetProfilePicture(val profilePicture: ImageBitmap): ActionProfile
}