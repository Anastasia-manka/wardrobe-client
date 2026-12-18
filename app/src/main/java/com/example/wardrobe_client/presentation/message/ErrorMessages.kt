package com.example.wardrobe_client.presentation.message

import androidx.annotation.StringRes
import com.example.wardrobe_client.R
import com.example.wardrobe_client.domain.model.AppError

@StringRes
fun Throwable.toMessageRes(): Int = when (this as? AppError ?: AppError.Unknown) {
    AppError.NoInternet -> R.string.error_no_internet
    AppError.ServerUnavailable -> R.string.error_server_unavailable
    AppError.InvalidCredentials -> R.string.error_invalid_credentials
    AppError.EmailTaken -> R.string.error_email_taken
    AppError.SessionExpired -> R.string.error_session_expired
    AppError.NotFound -> R.string.error_not_found
    AppError.Conflict -> R.string.error_conflict
    AppError.BadRequest -> R.string.error_bad_request
    AppError.Server -> R.string.error_server
    AppError.Unknown -> R.string.error_server
}
