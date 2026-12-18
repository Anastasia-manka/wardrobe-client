package com.example.wardrobe_client.domain.usecase.auth

import com.example.wardrobe_client.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionExpiredUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): Flow<Unit> = sessionRepository.sessionExpired
}
