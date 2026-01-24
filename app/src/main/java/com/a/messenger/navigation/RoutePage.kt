package com.a.messenger.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface RoutePage: NavKey {
    @Serializable
    data object PageSplash: RoutePage, NavKey

    @Serializable
    data object PageSignIn: RoutePage, NavKey

    @Serializable
    data object PageSignUp: RoutePage, NavKey

    @Serializable
    data class PageUserName(
        val isOnSetup: Boolean
    ): RoutePage, NavKey

    @Serializable
    data class PageUserDisplay(
        val isOnSetup: Boolean
    ): RoutePage, NavKey

    @Serializable
    data object PagerMain: RoutePage, NavKey

    @Serializable
    data class PageMessageBubble(
        val messageRoomId: String,
        val messageRoomSenderId: String
    ): RoutePage, NavKey

    @Serializable
    data object PageSearchUser: RoutePage, NavKey

    @Serializable
    data object PageEditProfile: RoutePage, NavKey
}