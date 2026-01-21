package com.a.messenger.action

sealed interface ActionProfile {
    data object BottomSheetEditProfilePicture: ActionProfile
}