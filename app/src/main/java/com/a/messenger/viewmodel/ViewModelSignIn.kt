package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionSignIn
import com.a.messenger.navigation.RoutePage
import com.a.messenger.repository.RepositoryAuth
import com.a.messenger.repository.ResponseAuth
import com.a.messenger.state.StateSignIn
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelSignIn(
    private val repositoryAuth: RepositoryAuth
): ViewModel() {
    private val _navigate = MutableSharedFlow<RoutePage>(replay = 1)
    val navigate = _navigate.asSharedFlow()

    private val _snackBarMessage = MutableSharedFlow<String>(replay = 1)
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateSignIn())
    val state = _state.onStart {

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateSignIn()
    )

    fun onAction(actionSignIn: ActionSignIn) {
        when (actionSignIn) {
            is ActionSignIn.TextFieldEmail -> {
                _state.update { it.copy(textFieldEmail = actionSignIn.email) }
            }
            is ActionSignIn.TextFieldPassword -> {
                _state.update { it.copy(textFieldPassword = actionSignIn.password) }
            }
            ActionSignIn.ButtonSignIn -> {
                buttonSignIn()
            }
        }
    }

    private fun buttonSignIn() {
        viewModelScope.launch {
            repositoryAuth.signIn(
                email = _state.value.textFieldEmail,
                password = _state.value.textFieldPassword
            ).onStart {
                _state.update { it.copy(isButtonSignInLoading = true) }
            }.onCompletion {
                _state.update { it.copy(isButtonSignInLoading = false) }
            }.collect { signInResult ->
                when (signInResult) {
                    is ResponseAuth.Success -> {
                        _snackBarMessage.emit(signInResult.successMessage)
                        _navigate.emit(RoutePage.PagerMain)
                    }
                    is ResponseAuth.Failed -> {
                        _snackBarMessage.emit(signInResult.failedMessage)
                    }
                }
            }
        }
    }
}