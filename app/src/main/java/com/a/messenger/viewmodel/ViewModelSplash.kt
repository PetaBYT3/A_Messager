package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.repository.RepositoryAuth
import com.a.messenger.state.StateSplash
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ViewModelSplash(
    private val repositoryAuth: RepositoryAuth
): ViewModel() {

    private val _state = MutableStateFlow(StateSplash())
    val state = _state.onStart {
        checkUserAuth()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateSplash()
    )

    private fun checkUserAuth() {
        viewModelScope.launch {
            repositoryAuth.getUserAuth().collect { userAuth ->
                when {
                    userAuth != null -> {
                        _state.update { it.copy(userAuth = userAuth) }
                    }
                    else -> {
                        _state.update { it.copy(userAuth = null) }
                    }
                }
            }
        }
    }

}