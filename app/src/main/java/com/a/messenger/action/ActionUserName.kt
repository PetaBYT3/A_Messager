package com.a.messenger.action

sealed interface ActionUserName {
    data class TextFieldUserName(val userName: String): ActionUserName
    data object ButtonSetUserName: ActionUserName
}