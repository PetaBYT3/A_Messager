package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.a.messenger.action.ActionSignUp
import com.a.messenger.navigation.RoutePage
import com.a.messenger.repository.RepositoryAuth
import com.a.messenger.repository.ResponseAuth
import com.a.messenger.state.StateSignUp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelSignUp(
    private val repositoryAuth: RepositoryAuth
): ViewModel() {
    private val _navigate = MutableSharedFlow<RoutePage>(replay = 1)
    val navigate = _navigate.asSharedFlow()

    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateSignUp())
    val state = _state.onStart {

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateSignUp()
    )

    fun onAction(actionSignUp: ActionSignUp) {
        when (actionSignUp) {
            is ActionSignUp.TextFieldEmail -> {
                _state.update { it.copy(textFieldEmail = actionSignUp.email) }
            }
            is ActionSignUp.TextFieldPassword -> {
                _state.update { it.copy(textFieldPassword = actionSignUp.password) }
            }
            is ActionSignUp.TextFieldRetypePassword -> {
                _state.update { it.copy(textFieldRetypePassword = actionSignUp.retypePassword) }
            }
            ActionSignUp.ButtonSignUp -> {
                buttonSignUp()
            }
        }
    }

    private fun buttonSignUp() {
        viewModelScope.launch {
            repositoryAuth.signUp(
                email = _state.value.textFieldEmail,
                password = _state.value.textFieldPassword,
                retypePassword = _state.value.textFieldRetypePassword
            ).onStart {
                _state.update { it.copy(isButtonSignUpLoading = true) }
            }.onCompletion {
                _state.update { it.copy(isButtonSignUpLoading = false) }
            }.collect { signUpResult ->
                when (signUpResult) {
                    is ResponseAuth.Success -> {
                        _snackBarMessage.emit(signUpResult.successMessage)
                        _navigate.emit(RoutePage.PageUserName(true))
                    }
                    is ResponseAuth.Failed -> {
                        _snackBarMessage.emit(signUpResult.failedMessage)
                    }
                }
            }
        }
    }

}