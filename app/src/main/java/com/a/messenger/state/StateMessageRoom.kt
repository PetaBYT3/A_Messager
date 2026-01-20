package com.a.messenger.state

import com.a.messenger.repository.DataClassMessageRoom

data class StateMessageRoom(
    val isMessageRoomListLoading: Boolean = false,
    val messageRoomList: List<DataClassMessageRoom> = emptyList()
)