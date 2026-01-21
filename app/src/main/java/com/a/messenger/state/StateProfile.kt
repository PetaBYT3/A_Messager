package com.a.messenger.state

import com.a.messenger.repository.DataClassUser

data class StateProfile(
    val currentUserData: DataClassUser? = null,

    val bottomSheetEditProfilePicture: Boolean = false
)
