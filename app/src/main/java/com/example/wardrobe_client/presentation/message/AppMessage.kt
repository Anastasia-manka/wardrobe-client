package com.example.wardrobe_client.presentation.message

import androidx.annotation.StringRes

enum class AppMessageType { Error, Info }

data class AppMessage(
    @StringRes val textRes: Int,
    val type: AppMessageType = AppMessageType.Error
)
