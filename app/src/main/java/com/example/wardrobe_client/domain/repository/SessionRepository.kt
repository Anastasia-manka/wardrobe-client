package com.example.wardrobe_client.domain.repository

import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val sessionExpired: Flow<Unit>
}
