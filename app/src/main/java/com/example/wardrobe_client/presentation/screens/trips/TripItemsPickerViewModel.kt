package com.example.wardrobe_client.presentation.screens.trips

import com.example.wardrobe_client.domain.usecase.clothing.GetCachedClothingItemsUseCase
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.flow.update
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.ClothingItem
import com.example.wardrobe_client.domain.usecase.clothing.GetClothingItemsUseCase
import com.example.wardrobe_client.domain.usecase.trip.AddItemToTripUseCase
import com.example.wardrobe_client.domain.usecase.trip.RemoveItemFromTripUseCase
import com.example.wardrobe_client.domain.usecase.trip.GetTripUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripItemsPickerUiState(
    val items: List<ClothingItem> = emptyList(),
    val addedItemIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TripItemsPickerViewModel @Inject constructor(
    private val getClothingItemsUseCase: GetClothingItemsUseCase,
    private val getCachedClothingItemsUseCase: GetCachedClothingItemsUseCase,
    private val getTripUseCase: GetTripUseCase,
    private val addItemToTripUseCase: AddItemToTripUseCase,
    private val removeItemFromTripUseCase: RemoveItemFromTripUseCase,
    savedStateHandle: SavedStateHandle,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val tripId: String = checkNotNull(savedStateHandle["tripId"])

    private val _uiState = MutableStateFlow(TripItemsPickerUiState())
    val uiState: StateFlow<TripItemsPickerUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private val syncMutex = Mutex()

    private fun load() {
        viewModelScope.launch {
            getTripUseCase(tripId)
                .onSuccess { trip ->
                    _uiState.update { state ->
                        state.copy(addedItemIds = trip.items.map { it.itemId }.toSet())
                    }
                }
        }
        viewModelScope.launch {
            val cached = getCachedClothingItemsUseCase()
            _uiState.update { it.copy(items = cached, isLoading = cached.isEmpty()) }
            getClothingItemsUseCase()
                .onSuccess { items ->
                    _uiState.update { it.copy(items = items, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    messageBus.showError(error)
                }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun toggleItem(itemId: String) {
        val add = itemId !in _uiState.value.addedItemIds
        setAdded(itemId, add)
        viewModelScope.launch {
            syncMutex.withLock {
                val result = if (add) {
                    addItemToTripUseCase(tripId, itemId)
                } else {
                    removeItemFromTripUseCase(tripId, itemId)
                }
                result.onFailure { error ->
                    setAdded(itemId, !add)
                    messageBus.showError(error)
                }
            }
        }
    }

    fun finishSync(onFinished: () -> Unit) {
        viewModelScope.launch {
            syncMutex.withLock { }
            onFinished()
        }
    }

    private fun setAdded(itemId: String, added: Boolean) {
        _uiState.update { state ->
            state.copy(
                addedItemIds = if (added) state.addedItemIds + itemId else state.addedItemIds - itemId
            )
        }
    }

    fun getTripId(): String = tripId

    fun filteredItems(): List<ClothingItem> {
        val query = _uiState.value.searchQuery.trim().lowercase()
        if (query.isBlank()) return _uiState.value.items
        return _uiState.value.items.filter {
            it.categoryName.lowercase().contains(query) ||
                    it.colorName.lowercase().contains(query) ||
                    it.categoryGroupName.lowercase().contains(query)
        }
    }
}