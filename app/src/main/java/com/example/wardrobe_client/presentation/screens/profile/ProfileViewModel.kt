package com.example.wardrobe_client.presentation.screens.profile

import com.example.wardrobe_client.domain.usecase.profile.GetCachedProfileUseCase
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.User
import com.example.wardrobe_client.domain.usecase.auth.DeleteAccountUseCase
import com.example.wardrobe_client.domain.usecase.auth.LogoutUseCase
import com.example.wardrobe_client.domain.usecase.profile.GetProfileUseCase
import com.example.wardrobe_client.domain.usecase.profile.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false,
    val isAccountDeleted: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val getCachedProfileUseCase: GetCachedProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            if (_uiState.value.user == null) {
                getCachedProfileUseCase()?.let { cached ->
                    _uiState.value = _uiState.value.copy(user = cached)
                }
            }
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.user == null)
            getProfileUseCase()
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(isLoading = false, user = user)
                }
                .onFailure { error ->
                    val hasData = _uiState.value.user != null
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    if (!hasData) messageBus.showError(error)
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.value = _uiState.value.copy(isLoggedOut = true)
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            deleteAccountUseCase()
                .onSuccess {
                    logoutUseCase()
                    _uiState.value = _uiState.value.copy(isAccountDeleted = true)
                }
                .onFailure { error ->
                    messageBus.showError(error)
                }
        }
    }

    fun showDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = true)
    }

    fun hideDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = false)
    }
}