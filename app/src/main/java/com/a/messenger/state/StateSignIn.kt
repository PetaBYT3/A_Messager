package com.a.messenger.state

data class StateSignIn(
    val textFieldEmail: String = "",
    val textFieldPassword: String = "",

    val isButtonSignInLoading: Boolean = false
)
