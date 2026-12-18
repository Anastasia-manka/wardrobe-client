package com.example.wardrobe_client.presentation.screens.auth

import com.example.wardrobe_client.presentation.message.AppMessageBus
import com.example.wardrobe_client.domain.model.AppError
import com.example.wardrobe_client.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.usecase.auth.RegisterUseCase
import com.example.wardrobe_client.domain.usecase.auth.SaveTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


data class RegisterUiState(
    val email: String = "",
    val name: String = "",
    val gender: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val isLoading: Boolean = false,
    val emailError: Boolean = false,
    val passwordConfirmError: Boolean = false,
    val isSuccess: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val saveTokenUseCase: SaveTokenUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email, emailError = false)
    }

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun onGenderChange(gender: String) {
        _uiState.value = _uiState.value.copy(gender = gender)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password, passwordConfirmError = false)
    }

    fun onPasswordConfirmChange(password: String) {
        _uiState.value = _uiState.value.copy(passwordConfirm = password, passwordConfirmError = false)
    }

    fun register() {
        val state = _uiState.value
        val email = state.email.trim()
        if (!EMAIL_REGEX.matches(email)) {
            _uiState.value = state.copy(emailError = true)
            messageBus.showError(R.string.error_invalid_email)
            return
        }
        if (state.password != state.passwordConfirm) {
            _uiState.value = state.copy(passwordConfirmError = true)
            messageBus.showError(R.string.error_passwords_mismatch)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            registerUseCase(
                email = email,
                name = state.name.trim(),
                gender = state.gender,
                password = state.password
            )
                .onSuccess { token ->
                    saveTokenUseCase(token)
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        emailError = error == AppError.EmailTaken
                    )
                    messageBus.showError(error)
                }
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
