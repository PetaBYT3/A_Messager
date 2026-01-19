package com.a.messenger.state

import com.google.firebase.auth.FirebaseUser

data class StateSplash(
    val userAuth: FirebaseUser? = null,
)