package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionUserName
import com.a.messenger.navigation.RoutePage
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.repository.ResponseUser
import com.a.messenger.state.StateUserName
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelUserName(
    private val repositoryUser: RepositoryUser
): ViewModel() {
    private val _navigate = MutableSharedFlow<RoutePage>(replay = 1)
    val navigate = _navigate.asSharedFlow()

    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateUserName())
    val state = _state.onStart {

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateUserName()
    )

    fun onAction(actionUserName: ActionUserName) {
        when (actionUserName) {
            is ActionUserName.TextFieldUserName -> {
                _state.update { it.copy(textFieldUserName = actionUserName.userName) }
            }
            ActionUserName.ButtonSetUserName -> {
                buttonSetUserName()
            }
        }
    }

    private fun buttonSetUserName() {
        viewModelScope.launch {
            repositoryUser.setUserName(
                userName = _state.value.textFieldUserName
            ).onStart {
                _state.update { it.copy(isButtonSetUserNameLoading = true) }
            }.onCompletion {
                _state.update { it.copy(isButtonSetUserNameLoading = true) }
            }.collect { setUserNameResult ->
                when (setUserNameResult) {
                    is ResponseUser.Success -> {
                        _snackBarMessage.emit(setUserNameResult.successMessage)
                        _navigate.emit(RoutePage.PageUserDisplay(true))
                    }
                    is ResponseUser.Failed -> {
                        _snackBarMessage.emit(setUserNameResult.failedMessage)
                    }
                }
            }
        }
    }

}