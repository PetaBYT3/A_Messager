package com.a.messenger.state

import com.a.messenger.repository.DataClassUser
import com.google.firebase.auth.FirebaseAuth

data class StateEditProfile(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,

    val currentUserData: DataClassUser? = null
)
