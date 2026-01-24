package com.a.messenger.viewmodel

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.a.messenger.action.ActionEditProfile
import com.a.messenger.extension.toBase64
import com.a.messenger.repository.RepositoryUser
import com.a.messenger.repository.ResponseUser
import com.a.messenger.state.StateEditProfile
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.util.toImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ViewModelEditProfile(
    private val repositoryUser: RepositoryUser
): ViewModel() {
    private val _snackBarMessage = MutableSharedFlow<String>()
    val snackBarMessage = _snackBarMessage.asSharedFlow()

    private val _state = MutableStateFlow(StateEditProfile())
    val state = _state.onStart {
        getUserById()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StateEditProfile()
    )

    private fun getUserById() {
        viewModelScope.launch {
            _state.value.currentUserId?.let { currentUserId ->
                repositoryUser.getUserById(
                    userId = currentUserId
                ).collect { getUserByIdResult ->
                    _state.update { it.copy(currentUserData = getUserByIdResult) }
                }
            }
        }
    }

    fun onAction(actionEditProfile: ActionEditProfile) {
        when (actionEditProfile) {
            ActionEditProfile.BottomSheetEditProfilePicture -> {
                _state.update { it.copy(bottomSheetEditProfilePicture = !it.bottomSheetEditProfilePicture) }
            }
            ActionEditProfile.BottomSheetDeleteProfilePicture -> {
                _state.update { it.copy(bottomSheetDeleteProfilePicture = !it.bottomSheetDeleteProfilePicture) }
            }
            is ActionEditProfile.CapturedImage -> {
                capturedImage(actionEditProfile.capturedImage)
            }
            is ActionEditProfile.PickedImage -> {
                pickedImage(actionEditProfile.pickedImage)
            }
            ActionEditProfile.OnCropImageCancel -> {
                _state.update { it.copy(chosenImage = null) }
            }
            is ActionEditProfile.SetProfilePicture -> {
                setProfilePicture(actionEditProfile.profilePicture)
            }
        }
    }

    private fun capturedImage(image: Bitmap?) {
        viewModelScope.launch {
            image?.let { capturedImage ->
                val imageBitmap = withContext(Dispatchers.Default) {
                    capturedImage.asImageBitmap()
                }
                _state.update { it.copy(chosenImage = imageBitmap) }
            }
        }
    }

    private fun pickedImage(image: PlatformFile?) {
        viewModelScope.launch {
            image?.let { pickedImage ->
                val imageBitmap = withContext(Dispatchers.Default) {
                    pickedImage.toImageBitmap()
                }
                _state.update { it.copy(chosenImage = imageBitmap) }
            }
        }
    }

    private fun setProfilePicture(profilePicture: ImageBitmap?) {
        viewModelScope.launch {
            val imageBase64 = withContext(Dispatchers.Default) {
                profilePicture?.toBase64()
            }

            repositoryUser.setProfilePicture(
                userProfilePicture = imageBase64
            ).onCompletion {
                _state.update { it.copy(chosenImage = null) }
            }.collect { setProfilePictureResult ->
                when (setProfilePictureResult) {
                    is ResponseUser.Success -> {
                        _snackBarMessage.emit(setProfilePictureResult.successMessage)
                    }
                    is ResponseUser.Failed -> {
                        _snackBarMessage.emit(setProfilePictureResult.failedMessage)
                    }
                }
            }
        }
    }
}