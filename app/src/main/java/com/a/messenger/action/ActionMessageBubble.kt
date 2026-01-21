package com.a.messenger.action

sealed interface ActionMessageBubble {
    data class GetInitialDataId(
        val messageRoomId: String,
        val messageRoomSenderId: String
    ): ActionMessageBubble
    data class TextFieldMessageBubbleText(val messageBubbleText: String): ActionMessageBubble
    data object ButtonSendMessageBubble: ActionMessageBubble
}