package com.example.wardrobe_client.data.session

import com.example.wardrobe_client.domain.repository.SessionRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor() : SessionRepository {

    private val expiredChannel = Channel<Unit>(Channel.CONFLATED)

    override val sessionExpired: Flow<Unit> = expiredChannel.receiveAsFlow()

    fun notifySessionExpired() {
        expiredChannel.trySend(Unit)
    }
}
