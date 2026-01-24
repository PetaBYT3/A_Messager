package com.a.messenger.state

import com.google.firebase.auth.FirebaseAuth

data class StateUserDisplay(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,
    val textFieldUserDisplay: String = "",
    val isButtonSetUserDisplayLoading: Boolean = false
)