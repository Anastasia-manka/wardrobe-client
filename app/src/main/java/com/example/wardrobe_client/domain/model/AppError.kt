package com.example.wardrobe_client.domain.model

sealed class AppError : Exception() {
    object NoInternet : AppError()
    object ServerUnavailable : AppError()
    object InvalidCredentials : AppError()
    object EmailTaken : AppError()
    object SessionExpired : AppError()
    object NotFound : AppError()
    object Conflict : AppError()
    object BadRequest : AppError()
    object Server : AppError()
    object Unknown : AppError()
}
