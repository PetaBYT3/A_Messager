package com.a.messenger.action

sealed interface ActionSearchUser {
    data class TextFieldSearchUser(val searchText: String): ActionSearchUser
    data object ButtonSearchUser: ActionSearchUser
    data class ButtonCreateMessageRoom(val targetParticipant: String): ActionSearchUser
}