package com.example.wardrobe_client.domain.usecase.outfit

import com.example.wardrobe_client.domain.repository.GalleryRepository
import javax.inject.Inject

class SaveOutfitPhotoUseCase @Inject constructor(
    private val galleryRepository: GalleryRepository
) {
    suspend operator fun invoke(coverUrl: String): Result<Unit> =
        galleryRepository.saveOutfitPhoto(coverUrl)
}
