package com.a.messenger.state

import androidx.compose.ui.graphics.ImageBitmap
import com.a.messenger.repository.DataClassUser
import com.google.firebase.auth.FirebaseAuth

data class StateEditProfile(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,

    val currentUserData: DataClassUser? = null,

    val bottomSheetEditProfilePicture: Boolean = false,
    val bottomSheetDeleteProfilePicture: Boolean = false,
    val chosenImage: ImageBitmap? = null,
    val croppedImage: ImageBitmap? = null
)
