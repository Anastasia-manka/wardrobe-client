package com.example.wardrobe_client.presentation.message

import androidx.annotation.StringRes
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppMessageBus @Inject constructor() {

    private val channel = Channel<AppMessage>(Channel.BUFFERED)

    val messages: Flow<AppMessage> = channel.receiveAsFlow()

    fun show(message: AppMessage) {
        channel.trySend(message)
    }

    fun showError(@StringRes textRes: Int) {
        show(AppMessage(textRes, AppMessageType.Error))
    }

    fun showError(error: Throwable) {
        showError(error.toMessageRes())
    }

    fun showInfo(@StringRes textRes: Int) {
        show(AppMessage(textRes, AppMessageType.Info))
    }
}
