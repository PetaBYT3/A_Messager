package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionSearchUser
import com.a.messenger.repository.RepositoryMessage
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.repository.ResponseMessage
import com.a.messenger.state.StateSearchUser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelSearchUser(
    private val repositoryUser: RepositoryUser,
    private val repositoryMessage: RepositoryMessage
): ViewModel() {
    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateSearchUser())
    val state = _state.onStart {

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateSearchUser()
    )

    fun onAction(actionSearchUser: ActionSearchUser) {
        when (actionSearchUser) {
            is ActionSearchUser.TextFieldSearchUser -> {
                _state.update { it.copy(textFieldSearchUser = actionSearchUser.searchText) }
            }
            ActionSearchUser.ButtonSearchUser -> {
                buttonSearchUser()
            }
            is ActionSearchUser.ButtonCreateMessageRoom -> {
                buttonCreateMessageRoom(actionSearchUser.targetParticipant)
            }
        }
    }

    private fun buttonSearchUser() {
        viewModelScope.launch {
            repositoryUser.getUserByUserName(
                searchText = _state.value.textFieldSearchUser
            ).onStart {

            }.collect { getUserByUserNameResult ->
                _state.update { it.copy(
                    searchUserResult = getUserByUserNameResult,
                ) }
            }
        }
    }

    private fun buttonCreateMessageRoom(
        targetParticipant: String
    ) {
        viewModelScope.launch {
            repositoryMessage.createMessageRoom(
                targetParticipant = targetParticipant
            ).collect { createMessageRoomResult ->
                when (createMessageRoomResult) {
                    is ResponseMessage.Success -> {
                        _snackBarMessage.emit(createMessageRoomResult.successMessage)
                    }
                    is ResponseMessage.Failed -> {
                        _snackBarMessage.emit(createMessageRoomResult.failedMessage)
                    }
                }
            }
        }
    }
}