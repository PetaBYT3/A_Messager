package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionUserDisplay
import com.a.messenger.navigation.RoutePage
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.repository.ResponseUser
import com.a.messenger.state.StateUserDisplay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelUserDisplay(
    private val repositoryUser: RepositoryUser
): ViewModel() {
    private val _navigate = MutableSharedFlow<RoutePage>(replay = 1)
    val navigate = _navigate.asSharedFlow()

    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateUserDisplay())
    val state = _state.onStart {
        getUserDisplay()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateUserDisplay()
    )

    private fun getUserDisplay() {
        viewModelScope.launch {
            _state.value.currentUserId?.let { currentUserId ->
                repositoryUser.getUserById(
                    userId = currentUserId
                ).collect { getUserByIdResult ->
                    _state.update { it.copy(textFieldUserDisplay = getUserByIdResult?.userDisplay ?: "") }
                }
            }
        }
    }

    fun onAction(actionUserDisplay: ActionUserDisplay) {
        when (actionUserDisplay) {
            is ActionUserDisplay.GetInitialState -> {
                _state.update { it.copy(isOnSetup = actionUserDisplay.isOnSetup) }
            }
            is ActionUserDisplay.TextFieldUserDisplay -> {
                _state.update { it.copy(textFieldUserDisplay = actionUserDisplay.userDisplay) }

            }
            ActionUserDisplay.ButtonSetUserDisplay -> {
                buttonSetUserDisplay()
            }
        }
    }

    private fun buttonSetUserDisplay() {
        viewModelScope.launch {
            repositoryUser.setUserDisplay(
                userDisplay = _state.value.textFieldUserDisplay
            ).onStart {
                _state.update { it.copy(isButtonSetUserDisplayLoading = true) }
            }.onCompletion {
                _state.update { it.copy(isButtonSetUserDisplayLoading = false) }

            }.collect { setUserDisplayResult ->
                when (setUserDisplayResult) {
                    is ResponseUser.Success -> {
                        _snackBarMessage.emit(setUserDisplayResult.successMessage)
                        if (_state.value.isOnSetup) {
                            _navigate.emit(RoutePage.PagerMain)
                        }
                    }
                    is ResponseUser.Failed -> {
                        _snackBarMessage.emit(setUserDisplayResult.failedMessage)
                    }
                }
            }
        }
    }

}