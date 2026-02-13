package com.a.messenger.state

import com.a.messenger.repository.DataClassMessageBubble
import com.a.messenger.repository.DataClassUser
import com.a.messenger.repository.ResponseMessage
import com.google.firebase.auth.FirebaseAuth

data class StateMessageBubble(
    val currentUserId: String? = FirebaseAuth.getInstance().currentUser?.uid,

    val messageRoomId: String = "",
    val messageRoomSenderId: String = "",
    val messageRoomSenderData: DataClassUser? = null,
    val isMessageRoomSenderFollowed: Boolean? = null,

    val messageBubbleResponse: ResponseMessage? = null,

    val messageBubbleList: List<DataClassMessageBubble> = emptyList(),

    val textFieldMessageText: String = ""
)
