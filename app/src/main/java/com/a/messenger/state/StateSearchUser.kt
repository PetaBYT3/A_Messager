package com.a.messenger.state

import com.a.messenger.repository.DataClassUser

data class StateSearchUser(
    val textFieldSearchUser: String = "",
    val searchUserResult: List<DataClassUser> = emptyList()
)
