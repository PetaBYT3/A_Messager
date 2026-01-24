package com.a.messenger.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.a.messenger.page.PageEditProfile
import com.a.messenger.page.PageMessageBubble
import com.a.messenger.page.PageSearchUser
import com.a.messenger.page.PageSignIn
import com.a.messenger.page.PageSignUp
import com.a.messenger.page.PageSplash
import com.a.messenger.page.PageUserDisplay
import com.a.messenger.page.PageUserName
import com.a.messenger.page.PagerMain
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun NavigationDisplay() {
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(RoutePage.PageSplash::class, RoutePage.PageSplash.serializer())
                    subclass(RoutePage.PageSignIn::class, RoutePage.PageSignIn.serializer())
                    subclass(RoutePage.PageSignUp::class, RoutePage.PageSignUp.serializer())
                    subclass(RoutePage.PageUserName::class, RoutePage.PageUserName.serializer())
                    subclass(RoutePage.PageUserDisplay::class, RoutePage.PageUserDisplay.serializer())
                    subclass(RoutePage.PagerMain::class, RoutePage.PagerMain.serializer())
                    subclass(RoutePage.PageEditProfile::class, RoutePage.PageEditProfile.serializer())
                }
            }
        },
        RoutePage.PageSplash
    )

    NavDisplay(
        backStack = backStack,
        entryProvider = { navKey ->
            when (navKey) {
                is RoutePage.PageSplash -> {
                    NavEntry(navKey) {
                        PageSplash(
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageSignIn -> {
                    NavEntry(navKey) {
                        PageSignIn(
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageSignUp -> {
                    NavEntry(navKey) {
                        PageSignUp(
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageUserName -> {
                    NavEntry(navKey) {
                        PageUserName(
                            isOnSetup = navKey.isOnSetup,
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageUserDisplay -> {
                    NavEntry(navKey) {
                        PageUserDisplay(
                            isOnSetup = navKey.isOnSetup,
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PagerMain -> {
                    NavEntry(navKey) {
                        PagerMain(
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageMessageBubble -> {
                    NavEntry(navKey) {
                        PageMessageBubble(
                            messageRoomId = navKey.messageRoomId,
                            messageRoomSenderId = navKey.messageRoomSenderId,
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageSearchUser -> {
                    NavEntry(navKey) {
                        PageSearchUser(
                            backStack = backStack
                        )
                    }
                }
                is RoutePage.PageEditProfile -> {
                    NavEntry(navKey) {
                        PageEditProfile(
                            backStack = backStack
                        )
                    }
                }
                else -> error("Unknown NavKey : $navKey")
            }
        },
        transitionSpec = {
            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
        },
        popTransitionSpec = {
            slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
        }
    )
}