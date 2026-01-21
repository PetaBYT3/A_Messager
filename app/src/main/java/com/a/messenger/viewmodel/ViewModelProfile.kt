package com.a.messenger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionProfile
import com.a.messenger.state.StateProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class ViewModelProfile(

): ViewModel() {
    private val _snackBarMessage = MutableSharedFlow<String>()
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateProfile())
    val state = _state.onStart {

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateProfile()
    )

    fun onAction(actionProfile: ActionProfile) {
        when (actionProfile) {
            ActionProfile.BottomSheetEditProfilePicture -> {
                _state.update { it.copy(bottomSheetEditProfilePicture = !it.bottomSheetEditProfilePicture) }
            }
        }
    }
}