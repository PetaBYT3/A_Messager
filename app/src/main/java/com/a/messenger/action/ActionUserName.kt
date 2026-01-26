package com.a.messenger.action

sealed interface ActionUserName {
    data class GetInitialState(val isOnSetup: Boolean): ActionUserName
    data class TextFieldUserName(val userName: String): ActionUserName
    data object ButtonSetUserName: ActionUserName
}