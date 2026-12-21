package com.example.wardrobe_client.presentation.screens.outfits

import com.example.wardrobe_client.domain.model.ClothingItem
import com.example.wardrobe_client.domain.usecase.outfit.GetCachedOutfitsUseCase
import com.example.wardrobe_client.domain.usecase.clothing.GetCachedClothingItemsUseCase
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.Outfit
import com.example.wardrobe_client.domain.usecase.clothing.GetClothingItemsUseCase
import com.example.wardrobe_client.domain.usecase.outfit.DeleteOutfitUseCase
import com.example.wardrobe_client.domain.usecase.outfit.GetOutfitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OutfitDetailUiState(
    val outfit: Outfit? = null,
    val isLoading: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class OutfitDetailViewModel @Inject constructor(
    private val getOutfitUseCase: GetOutfitUseCase,
    private val deleteOutfitUseCase: DeleteOutfitUseCase,
    private val getClothingItemsUseCase: GetClothingItemsUseCase,
    private val getCachedClothingItemsUseCase: GetCachedClothingItemsUseCase,
    private val getCachedOutfitsUseCase: GetCachedOutfitsUseCase,
    savedStateHandle: SavedStateHandle,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val outfitId: String = checkNotNull(savedStateHandle["outfitId"])

    private val _uiState = MutableStateFlow(OutfitDetailUiState())
    val uiState: StateFlow<OutfitDetailUiState> = _uiState.asStateFlow()

    fun loadOutfit() {
        viewModelScope.launch {
            if (_uiState.value.outfit == null) {
                getCachedOutfitsUseCase()
                    .find { it.id == outfitId }
                    ?.let { cached ->
                        val cachedItems = getCachedClothingItemsUseCase()
                        _uiState.update { it.copy(outfit = cached.withItemImages(cachedItems)) }
                    }
            }
            _uiState.update { it.copy(isLoading = it.outfit == null) }

            val outfitRequest = async { getOutfitUseCase(outfitId) }
            val itemsRequest = async { getClothingItemsUseCase() }

            val outfit = outfitRequest.await().getOrElse { error ->
                _uiState.update { it.copy(isLoading = false) }
                messageBus.showError(error)
                return@launch
            }
            val items = itemsRequest.await().getOrNull() ?: getCachedClothingItemsUseCase()
            _uiState.update {
                it.copy(isLoading = false, outfit = outfit.withItemImages(items))
            }
        }
    }

    private fun Outfit.withItemImages(items: List<ClothingItem>): Outfit = copy(
        items = this.items.map { outfitItem ->
            val found = items.find { it.id == outfitItem.itemId }
            outfitItem.copy(imageUrl = found?.imageUrl ?: outfitItem.imageUrl)
        }
    )

    fun deleteOutfit() {
        viewModelScope.launch {
            deleteOutfitUseCase(outfitId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isDeleted = true)
                }
                .onFailure { error ->
                    messageBus.showError(error)
                }
        }
    }
}