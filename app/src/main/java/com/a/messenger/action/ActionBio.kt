package com.a.messenger.action

sealed interface ActionBio {
    data class TextFieldBio(val textFieldBio: String): ActionBio
    data object ButtonSetUserBio: ActionBio
}