package com.a.messenger.action

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import io.github.vinceglb.filekit.PlatformFile

sealed interface ActionEditProfile {
    data object BottomSheetEditProfilePicture: ActionEditProfile
    data object BottomSheetDeleteProfilePicture: ActionEditProfile
    data class CapturedImage(val capturedImage: Bitmap?): ActionEditProfile
    data class PickedImage(val pickedImage: PlatformFile?): ActionEditProfile
    data object OnCropImageCancel: ActionEditProfile
    data class SetProfilePicture(val profilePicture: ImageBitmap): ActionEditProfile
}