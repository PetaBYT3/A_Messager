package com.a.messenger.action

sealed interface ActionUserDisplay {
    data class GetInitialState(val isOnSetup: Boolean): ActionUserDisplay
    data class TextFieldUserDisplay(val userDisplay: String): ActionUserDisplay
    data object ButtonSetUserDisplay: ActionUserDisplay
}