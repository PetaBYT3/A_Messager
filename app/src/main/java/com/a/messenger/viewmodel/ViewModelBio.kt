package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionBio
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.repository.ResponseUser
import com.a.messenger.state.StateBio
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelBio(
    private val repositoryUser: RepositoryUser
): ViewModel() {
    private val _snackBarMessage = MutableSharedFlow<String>()
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateBio())
    val state = _state.onStart {
        getUserBio()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateBio()
    )

    private fun getUserBio() {
        viewModelScope.launch {
            _state.value.currentUserId?.let { currentUserId ->
                repositoryUser.getUserById(
                    userId = currentUserId
                ).collect { getUserByIdResult ->
                    _state.update { it.copy(textFieldBio = getUserByIdResult?.userBio ?: "") }
                }
            }
        }
    }

    fun onAction(actionBio: ActionBio) {
        when (actionBio) {
            is ActionBio.TextFieldBio -> {
                _state.update { it.copy(textFieldBio = actionBio.textFieldBio) }
            }
            ActionBio.ButtonSetUserBio -> {
                buttonSetUserBio()
            }
        }
    }

    private fun buttonSetUserBio() {
        viewModelScope.launch {
            repositoryUser.setUserBio(
                userBio = _state.value.textFieldBio
            ).collect { setUserBioResult ->
                when (setUserBioResult) {
                    is ResponseUser.Success -> {
                        _snackBarMessage.emit(setUserBioResult.successMessage)
                    }
                    is ResponseUser.Failed -> {
                        _snackBarMessage.emit(setUserBioResult.failedMessage)
                    }
                }
            }
        }
    }
}