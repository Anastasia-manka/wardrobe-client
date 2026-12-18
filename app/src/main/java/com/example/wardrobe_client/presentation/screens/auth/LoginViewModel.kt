package com.example.wardrobe_client.presentation.screens.auth

import com.example.wardrobe_client.presentation.message.AppMessageBus
import com.example.wardrobe_client.domain.model.AppError
import com.example.wardrobe_client.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.usecase.auth.LoginUseCase
import com.example.wardrobe_client.domain.usecase.auth.SaveTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val emailError: Boolean = false,
    val passwordError: Boolean = false,
    val isSuccess: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val saveTokenUseCase: SaveTokenUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email, emailError = false)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password, passwordError = false)
    }

    fun login() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(
                emailError = state.email.isBlank(),
                passwordError = state.password.isBlank()
            )
            messageBus.showError(R.string.error_fill_all_fields)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            loginUseCase(state.email.trim(), state.password)
                .onSuccess { token ->
                    saveTokenUseCase(token)
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                }
                .onFailure { error ->
                    val wrongCredentials = error == AppError.InvalidCredentials
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        emailError = wrongCredentials,
                        passwordError = wrongCredentials
                    )
                    messageBus.showError(error)
                }
        }
    }
}
