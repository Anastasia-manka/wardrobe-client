package com.example.wardrobe_client.presentation.screens.clothing

import com.example.wardrobe_client.domain.model.matchesFilters
import kotlinx.coroutines.Job
import com.example.wardrobe_client.domain.usecase.clothing.GetCachedClothingItemsUseCase
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.ClothingItem
import com.example.wardrobe_client.domain.model.References
import com.example.wardrobe_client.domain.usecase.GetReferencesUseCase
import com.example.wardrobe_client.domain.usecase.clothing.GetClothingItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClothingUiState(
    val items: List<ClothingItem> = emptyList(),
    val filteredItems: List<ClothingItem> = emptyList(),
    val searchQuery: String = "",
    val references: References? = null,
    val isLoading: Boolean = false,
    val isFirstLoad: Boolean = true,
    val error: String? = null,
    val selectedCategoryId: String? = null,
    val selectedSeasonId: String? = null,
    val selectedColorId: String? = null,
    val selectedMaterialId: String? = null,
    val selectedLabelId: String? = null
)

@HiltViewModel
class ClothingViewModel @Inject constructor(
    private val getClothingItemsUseCase: GetClothingItemsUseCase,
    private val getCachedClothingItemsUseCase: GetCachedClothingItemsUseCase,
    private val getReferencesUseCase: GetReferencesUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClothingUiState())
    val uiState: StateFlow<ClothingUiState> = _uiState.asStateFlow()

    init {
        loadReferences()
    }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.items.isEmpty() && !state.hasActiveFilters()) {
                val cached = getCachedClothingItemsUseCase()
                if (cached.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(items = cached)
                    filterItems()
                }
            }
            _uiState.value = _uiState.value.copy(
                isFirstLoad = false,
                isLoading = _uiState.value.items.isEmpty()
            )
            fetchItems()
        }
    }

    private fun loadReferences() {
        viewModelScope.launch {
            getReferencesUseCase()
                .onSuccess { references ->
                    _uiState.value = _uiState.value.copy(references = references)
                }
        }
    }

    private var loadJob: Job? = null

    fun loadItems() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { fetchItems() }
    }

    private fun reloadForFilters() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val state = _uiState.value
            val cached = getCachedClothingItemsUseCase()
            if (cached.isNotEmpty()) {
                _uiState.value = _uiState.value.copy(
                    items = cached.filter {
                        it.matchesFilters(
                            state.selectedCategoryId,
                            state.selectedSeasonId,
                            state.selectedColorId,
                            state.selectedMaterialId,
                            state.selectedLabelId
                        )
                    }
                )
                filterItems()
            }
            fetchItems()
        }
    }

    fun resetSearchAndFilters() {
        val state = _uiState.value
        if (state.searchQuery.isEmpty() && !state.hasActiveFilters()) return
        _uiState.value = state.copy(
            searchQuery = "",
            selectedCategoryId = null,
            selectedSeasonId = null,
            selectedColorId = null,
            selectedMaterialId = null,
            selectedLabelId = null
        )
        reloadForFilters()
    }

    private suspend fun fetchItems() {
        run {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.items.isEmpty())
            val state = _uiState.value
            getClothingItemsUseCase(
                categoryId = state.selectedCategoryId,
                seasonId = state.selectedSeasonId,
                colorId = state.selectedColorId,
                materialId = state.selectedMaterialId,
                labelId = state.selectedLabelId
            )
                .onSuccess { items ->
                    android.util.Log.d("ClothingVM", "Loaded ${items.size} items")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        items = items,
                        filteredItems = items
                    )
                    filterItems()
                }
                .onFailure { error ->
                    android.util.Log.e("ClothingVM", "Error: ${error.message}")
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    messageBus.showError(error)
                }
        }
    }

    fun onCategoryFilter(categoryId: String?) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
        reloadForFilters()
    }

    fun onSeasonFilter(seasonId: String?) {
        _uiState.value = _uiState.value.copy(selectedSeasonId = seasonId)
        reloadForFilters()
    }

    fun onColorFilter(colorId: String?) {
        _uiState.value = _uiState.value.copy(selectedColorId = colorId)
        reloadForFilters()
    }

    fun onMaterialFilter(materialId: String?) {
        _uiState.value = _uiState.value.copy(selectedMaterialId = materialId)
        reloadForFilters()
    }

    fun onLabelFilter(labelId: String?) {
        _uiState.value = _uiState.value.copy(selectedLabelId = labelId)
        reloadForFilters()
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedCategoryId = null,
            selectedSeasonId = null,
            selectedColorId = null,
            selectedMaterialId = null,
            selectedLabelId = null
        )
        reloadForFilters()
    }

    fun onSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        filterItems()
    }

    private fun filterItems() {
        val query = _uiState.value.searchQuery.lowercase().trim()
        val items = _uiState.value.items
        val refs = _uiState.value.references

        val filtered = if (query.isEmpty()) {
            items
        } else {
            items.filter { item ->
                val categoryName = refs?.categoryGroups
                    ?.flatMap { it.categories }
                    ?.find { it.id == item.categoryId }
                    ?.name?.lowercase() ?: ""
                val colorName = refs?.colors
                    ?.find { it.id == item.colorId }
                    ?.name?.lowercase() ?: ""
                val materialName = refs?.materials
                    ?.find { it.id == item.materialId }
                    ?.name?.lowercase() ?: ""
                val seasonNames = refs?.seasons
                    ?.filter { item.seasonIds.contains(it.id) }
                    ?.map { it.name.lowercase() } ?: emptyList()

                categoryName.contains(query) ||
                        colorName.contains(query) ||
                        materialName.contains(query) ||
                        seasonNames.any { it.contains(query) }
            }
        }

        android.util.Log.d("ClothingVM", "filtered=${filtered.size}")
        _uiState.value = _uiState.value.copy(filteredItems = filtered)
    }
}

private fun ClothingUiState.hasActiveFilters(): Boolean =
    listOf(selectedCategoryId, selectedSeasonId, selectedColorId, selectedMaterialId, selectedLabelId)
        .any { it != null }
