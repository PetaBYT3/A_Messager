package com.a.messenger.state

import com.a.messenger.repository.DataClassMessageBubble
import com.a.messenger.repository.DataClassUser

data class StateMessageBubble(
    val messageRoomId: String = "",
    val messageRoomSenderId: String = "",
    val messageRoomSenderData: DataClassUser? = null,

    val messageBubbleList: List<DataClassMessageBubble> = emptyList(),

    val textFieldMessageText: String = ""
)
