package com.example.wardrobe_client.presentation.screens.trips

import com.example.wardrobe_client.domain.usecase.trip.GetCachedTripsUseCase
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.Trip
import com.example.wardrobe_client.domain.usecase.trip.GetTripsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripsUiState(
    val trips: List<Trip> = emptyList(),
    val isLoading: Boolean = false,
    val isFirstLoad: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val getTripsUseCase: GetTripsUseCase,
    private val getCachedTripsUseCase: GetCachedTripsUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripsUiState())
    val uiState: StateFlow<TripsUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            if (_uiState.value.trips.isEmpty()) {
                val cached = getCachedTripsUseCase()
                if (cached.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(trips = cached)
                }
            }
            _uiState.value = _uiState.value.copy(
                isFirstLoad = false,
                isLoading = _uiState.value.trips.isEmpty()
            )
            loadTrips()
        }
    }

    fun loadTrips() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.trips.isEmpty())
            getTripsUseCase()
                .onSuccess { trips ->
                    _uiState.value = _uiState.value.copy(isLoading = false, trips = trips)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    messageBus.showError(error)
                }
        }
    }
}