package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionMessageBubble
import com.a.messenger.repository.RepositoryMessage
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.repository.ResponseMessage
import com.a.messenger.state.StateMessageBubble
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelMessageBubble(
    private val repositoryUser: RepositoryUser,
    private val repositoryMessage: RepositoryMessage
): ViewModel() {
    private val _snackBarMessage = MutableSharedFlow<String>()
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateMessageBubble())
    val state = _state.onStart {
        getMessageSender()
        getMessageBubble()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateMessageBubble()
    )

    private fun getMessageSender() {
        viewModelScope.launch {
            repositoryUser.getUserById(
                userId = _state.value.messageRoomSenderId
            ).collect { getUserByIdResult ->
                _state.update { it.copy(messageRoomSenderData = getUserByIdResult) }
            }
        }
    }

    private fun getMessageBubble() {
        viewModelScope.launch {
            repositoryMessage.getMessageBubble(
                messageRoomId = _state.value.messageRoomId
            ).collect { getMessageBubbleResult ->
                _state.update { it.copy(messageBubbleList = getMessageBubbleResult) }
            }
        }
    }

    fun onAction(actionMessageBubble: ActionMessageBubble) {
        when (actionMessageBubble) {
            is ActionMessageBubble.GetInitialDataId -> {
                _state.update { it.copy(
                    messageRoomId = actionMessageBubble.messageRoomId,
                    messageRoomSenderId = actionMessageBubble.messageRoomSenderId
                ) }
            }
            is ActionMessageBubble.TextFieldMessageBubbleText -> {
                _state.update { it.copy(textFieldMessageText = actionMessageBubble.messageBubbleText) }
            }
            ActionMessageBubble.ButtonSendMessageBubble -> {
                buttonSendMessageBubble()
            }
        }
    }

    private fun buttonSendMessageBubble() {
        viewModelScope.launch {
            repositoryMessage.sendMessageBubble(
                messageRoomId = _state.value.messageRoomId,
                messageBubbleImage = null,
                messageBubbleText = _state.value.textFieldMessageText
            ).onCompletion {
                _state.update { it.copy(textFieldMessageText = "") }
            }.collect { sendMessageBubbleResult ->
                when (sendMessageBubbleResult) {
                    is ResponseMessage.Success -> {
                        _snackBarMessage.emit(sendMessageBubbleResult.successMessage)
                    }
                    is ResponseMessage.Failed -> {
                        _snackBarMessage.emit(sendMessageBubbleResult.failedMessage)
                    }
                }
            }
        }
    }
}