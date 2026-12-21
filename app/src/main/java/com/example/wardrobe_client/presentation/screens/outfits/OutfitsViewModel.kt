package com.example.wardrobe_client.presentation.screens.outfits

import com.example.wardrobe_client.domain.usecase.outfit.GetCachedOutfitsUseCase
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.Outfit
import com.example.wardrobe_client.domain.model.References
import com.example.wardrobe_client.domain.usecase.GetReferencesUseCase
import com.example.wardrobe_client.domain.usecase.outfit.GetOutfitsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OutfitsUiState(
    val outfits: List<Outfit> = emptyList(),
    val filteredOutfits: List<Outfit> = emptyList(),
    val references: References? = null,
    val searchQuery: String = "",
    val selectedStyleId: String? = null,
    val isLoading: Boolean = false,
    val isFirstLoad: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class OutfitsViewModel @Inject constructor(
    private val getOutfitsUseCase: GetOutfitsUseCase,
    private val getCachedOutfitsUseCase: GetCachedOutfitsUseCase,
    private val getReferencesUseCase: GetReferencesUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(OutfitsUiState())
    val uiState: StateFlow<OutfitsUiState> = _uiState.asStateFlow()

    init {
        loadReferences()
    }

    fun refresh() {
        viewModelScope.launch {
            if (_uiState.value.outfits.isEmpty()) {
                val cached = getCachedOutfitsUseCase()
                if (cached.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(outfits = cached)
                    applyFilters()
                }
            }
            _uiState.value = _uiState.value.copy(
                isFirstLoad = false,
                isLoading = _uiState.value.outfits.isEmpty()
            )
            loadOutfits()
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

    fun loadOutfits() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.outfits.isEmpty())
            getOutfitsUseCase()
                .onSuccess { outfits ->
                    _uiState.value = _uiState.value.copy(isLoading = false, outfits = outfits)
                    applyFilters()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    messageBus.showError(error)
                }
        }
    }

    fun onSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun onStyleFilter(styleId: String?) {
        _uiState.value = _uiState.value.copy(selectedStyleId = styleId)
        applyFilters()
    }

    fun resetSearchAndFilters() {
        _uiState.value = _uiState.value.copy(searchQuery = "", selectedStyleId = null)
        applyFilters()
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(selectedStyleId = null)
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        val query = state.searchQuery.lowercase().trim()
        val filtered = state.outfits
            .filter { state.selectedStyleId == null || it.styleId == state.selectedStyleId }
            .filter { query.isEmpty() || it.styleName.lowercase().contains(query) }
        _uiState.value = state.copy(filteredOutfits = filtered)
    }
}
