package com.example.wardrobe_client.presentation

import androidx.lifecycle.ViewModel
import com.example.wardrobe_client.R
import com.example.wardrobe_client.domain.usecase.auth.ObserveSessionExpiredUseCase
import com.example.wardrobe_client.presentation.message.AppMessage
import com.example.wardrobe_client.presentation.message.AppMessageBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    observeSessionExpiredUseCase: ObserveSessionExpiredUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    val messages: Flow<AppMessage> = messageBus.messages

    val sessionExpired: Flow<Unit> = observeSessionExpiredUseCase()

    fun onSessionExpired() {
        messageBus.showError(R.string.error_session_expired)
    }
}
