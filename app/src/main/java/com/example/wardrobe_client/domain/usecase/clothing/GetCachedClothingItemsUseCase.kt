package com.example.wardrobe_client.domain.usecase.clothing

import com.example.wardrobe_client.domain.model.ClothingItem
import com.example.wardrobe_client.domain.repository.ClothingItemRepository
import javax.inject.Inject

class GetCachedClothingItemsUseCase @Inject constructor(
    private val repository: ClothingItemRepository
) {
    suspend operator fun invoke(): List<ClothingItem> = repository.getCachedItems()
}
