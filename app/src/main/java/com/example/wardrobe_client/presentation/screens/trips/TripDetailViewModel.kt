package com.example.wardrobe_client.presentation.screens.trips

import com.example.wardrobe_client.domain.model.TripItem
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.flow.update
import com.example.wardrobe_client.presentation.message.AppMessageBus
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.example.wardrobe_client.domain.model.Trip
import com.example.wardrobe_client.domain.usecase.trip.AddItemToTripUseCase
import com.example.wardrobe_client.domain.usecase.trip.DeleteTripUseCase
import com.example.wardrobe_client.domain.usecase.trip.GetTripUseCase
import com.example.wardrobe_client.domain.usecase.trip.RemoveItemFromTripUseCase
import com.example.wardrobe_client.domain.usecase.trip.UpdatePackingStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripDetailUiState(
    val trip: Trip? = null,
    val isLoading: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TripDetailViewModel @Inject constructor(
    private val getTripUseCase: GetTripUseCase,
    private val deleteTripUseCase: DeleteTripUseCase,
    private val addItemToTripUseCase: AddItemToTripUseCase,
    private val updatePackingStatusUseCase: UpdatePackingStatusUseCase,
    private val removeItemFromTripUseCase: RemoveItemFromTripUseCase,
    savedStateHandle: SavedStateHandle,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val tripId: String = checkNotNull(savedStateHandle["tripId"])

    private val _uiState = MutableStateFlow(TripDetailUiState())
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    fun loadTrip() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.trip == null)
            getTripUseCase(tripId)
                .onSuccess { trip ->
                    _uiState.value = _uiState.value.copy(isLoading = false, trip = trip)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    messageBus.showError(error)
                }
        }
    }

    fun deleteTrip(context: Context) {
        viewModelScope.launch {
            WorkManager.getInstance(context).cancelUniqueWork(tripId)
            deleteTripUseCase(tripId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isDeleted = true)
                }
        }
    }

    private val syncMutex = Mutex()

    fun updatePackingStatus(itemId: String, isPacked: Boolean) {
        setPacked(itemId, isPacked)
        viewModelScope.launch(NonCancellable) {
            syncMutex.withLock {
                updatePackingStatusUseCase(tripId, itemId, isPacked)
                    .onFailure { error ->
                        setPacked(itemId, !isPacked)
                        messageBus.showError(error)
                    }
            }
        }
    }

    fun removeItem(itemId: String) {
        updateTripItems { items -> items.filterNot { it.itemId == itemId } }
        viewModelScope.launch(NonCancellable) {
            syncMutex.withLock {
                removeItemFromTripUseCase(tripId, itemId)
                    .onFailure { error ->
                        messageBus.showError(error)
                        loadTrip()
                    }
            }
        }
    }

    private fun setPacked(itemId: String, isPacked: Boolean) {
        updateTripItems { items ->
            items.map { if (it.itemId == itemId) it.copy(isPacked = isPacked) else it }
        }
    }

    private fun updateTripItems(transform: (List<TripItem>) -> List<TripItem>) {
        _uiState.update { state ->
            val trip = state.trip ?: return@update state
            state.copy(trip = trip.copy(items = transform(trip.items)))
        }
    }
}