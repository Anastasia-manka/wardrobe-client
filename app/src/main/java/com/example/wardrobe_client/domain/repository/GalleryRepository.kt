package com.example.wardrobe_client.domain.repository

interface GalleryRepository {
    suspend fun saveOutfitPhoto(coverUrl: String): Result<Unit>
}
