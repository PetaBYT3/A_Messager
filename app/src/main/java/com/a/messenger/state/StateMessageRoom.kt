package com.a.messenger.state

import com.a.messenger.repository.DataClassMessageRoom
import com.a.messenger.repository.ResponseMessage
import com.google.firebase.auth.FirebaseAuth

data class StateMessageRoom(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,

    val messageRoomResponse: ResponseMessage? = null,
)