package com.a.messenger.state

import com.google.firebase.auth.FirebaseAuth

data class StateBio(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,
    val textFieldBio: String = "",
    val isButtonSetBioLoading: Boolean = false,
)
