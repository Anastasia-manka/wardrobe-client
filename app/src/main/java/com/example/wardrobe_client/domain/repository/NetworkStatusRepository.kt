package com.example.wardrobe_client.domain.repository

import kotlinx.coroutines.flow.Flow

interface NetworkStatusRepository {
    val isOnline: Flow<Boolean>
}
