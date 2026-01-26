package com.a.messenger.state

import com.google.firebase.auth.FirebaseAuth

data class StateUserName(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,

    val isOnSetup: Boolean = false,
    val textFieldUserName: String = "",
    val isButtonSetUserNameLoading: Boolean = false
)
