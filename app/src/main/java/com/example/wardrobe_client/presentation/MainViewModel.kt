package com.example.wardrobe_client.presentation

import com.example.wardrobe_client.domain.usecase.auth.LogoutUseCase
import com.example.wardrobe_client.presentation.navigation.Screen
import com.example.wardrobe_client.domain.usecase.auth.GetTokenUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.R
import com.example.wardrobe_client.domain.usecase.auth.ObserveSessionExpiredUseCase
import com.example.wardrobe_client.domain.usecase.network.ObserveNetworkStatusUseCase
import com.example.wardrobe_client.presentation.message.AppMessage
import com.example.wardrobe_client.presentation.message.AppMessageBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    observeSessionExpiredUseCase: ObserveSessionExpiredUseCase,
    private val getTokenUseCase: GetTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeNetworkStatusUseCase: ObserveNetworkStatusUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    val messages: Flow<AppMessage> = messageBus.messages

    val sessionExpired: Flow<Unit> = observeSessionExpiredUseCase()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val token = getTokenUseCase()
            _startDestination.value = if (token.isNullOrBlank()) {
                Screen.Login.route
            } else {
                Screen.Clothing.route
            }
        }
        viewModelScope.launch {
            var wasOffline = false
            observeNetworkStatusUseCase().collect { online ->
                _isOnline.value = online
                if (!online) {
                    wasOffline = true
                } else if (wasOffline) {
                    wasOffline = false
                    messageBus.showInfo(R.string.network_restored)
                }
            }
        }
    }

    fun onSessionExpired() {
        messageBus.showError(R.string.error_session_expired)
        viewModelScope.launch {
            logoutUseCase()
        }
    }
}
