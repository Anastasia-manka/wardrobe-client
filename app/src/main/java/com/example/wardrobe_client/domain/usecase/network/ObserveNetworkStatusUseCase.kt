package com.example.wardrobe_client.domain.usecase.network

import com.example.wardrobe_client.domain.repository.NetworkStatusRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveNetworkStatusUseCase @Inject constructor(
    private val networkStatusRepository: NetworkStatusRepository
) {
    operator fun invoke(): Flow<Boolean> = networkStatusRepository.isOnline
}
