package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionMessageRoom
import com.a.messenger.repository.RepositoryMessage
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.state.StateMessageRoom
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelMessageRoom(
    private val repositoryUser: RepositoryUser,
    private val repositoryMessage: RepositoryMessage
): ViewModel() {
    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateMessageRoom())
    val state = _state.onStart {
        getMessageRoom()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateMessageRoom()
    )

    private fun getMessageRoom() {
        viewModelScope.launch {
            val currentUser = FirebaseAuth.getInstance().currentUser?.uid

            repositoryMessage.getMessageRoom().onStart {
                _state.update { it.copy(isMessageRoomListLoading = true) }
            }.collect { messageRoomList ->
                val updatedMessageRoomList = messageRoomList.map { messageRoom ->
                    val messageRoomSenderId = messageRoom.messageRoomParticipant.find { it != currentUser }

                    val messageRoomSenderData = when {
                        messageRoomSenderId != null -> {
                            repositoryUser.getUserById(messageRoomSenderId).firstOrNull()
                        }
                        else -> {
                            null
                        }
                    }

                    messageRoom.copy(messageRoomSender = messageRoomSenderData)
                }

                _state.update { it.copy(
                    messageRoomList = updatedMessageRoomList,
                    isMessageRoomListLoading = false
                ) }
            }
        }
    }

    fun onAction(actionMessageRoom: ActionMessageRoom) {
        when (actionMessageRoom) {
            else -> {}
        }
    }
}