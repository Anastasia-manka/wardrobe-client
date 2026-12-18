package com.example.wardrobe_client.presentation.screens.trips

import com.example.wardrobe_client.R
import com.example.wardrobe_client.presentation.message.AppMessageBus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.domain.model.ReferenceItem
import com.example.wardrobe_client.domain.model.References
import com.example.wardrobe_client.domain.model.Trip
import com.example.wardrobe_client.domain.usecase.GetReferencesUseCase
import com.example.wardrobe_client.domain.usecase.trip.CreateTripUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit

enum class TripFormField { Name, Date, Type, Climate, Luggage }

data class AddTripUiState(
    val name: String = "",
    val tripDate: String = "",
    val tripTypeId: String = "",
    val climateId: String = "",
    val luggageTypeId: String = "",
    val selectedActivities: List<ReferenceItem> = emptyList(),
    val references: References? = null,
    val isLoading: Boolean = false,
    val savedTripId: String? = null,
    val invalidFields: Set<TripFormField> = emptySet()
)

@HiltViewModel
class AddTripViewModel @Inject constructor(
    private val createTripUseCase: CreateTripUseCase,
    private val getReferencesUseCase: GetReferencesUseCase,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTripUiState())
    val uiState: StateFlow<AddTripUiState> = _uiState.asStateFlow()

    init {
        loadReferences()
    }

    private fun loadReferences() {
        viewModelScope.launch {
            getReferencesUseCase()
                .onSuccess { references ->
                    _uiState.value = _uiState.value.copy(references = references)
                }
        }
    }

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            invalidFields = _uiState.value.invalidFields - TripFormField.Name
        )
    }

    fun onDateChange(date: String) {
        _uiState.value = _uiState.value.copy(
            tripDate = date,
            invalidFields = _uiState.value.invalidFields - TripFormField.Date
        )
    }

    fun onTripTypeChange(id: String) {
        _uiState.value = _uiState.value.copy(
            tripTypeId = id,
            invalidFields = _uiState.value.invalidFields - TripFormField.Type
        )
    }

    fun onClimateChange(id: String) {
        _uiState.value = _uiState.value.copy(
            climateId = id,
            invalidFields = _uiState.value.invalidFields - TripFormField.Climate
        )
    }

    fun onLuggageTypeChange(id: String) {
        _uiState.value = _uiState.value.copy(
            luggageTypeId = id,
            invalidFields = _uiState.value.invalidFields - TripFormField.Luggage
        )
    }

    fun onActivityToggle(activity: ReferenceItem) {
        val current = _uiState.value.selectedActivities.toMutableList()
        if (current.any { it.id == activity.id }) current.removeAll { it.id == activity.id }
        else current.add(activity)
        _uiState.value = _uiState.value.copy(selectedActivities = current)
    }

    fun save(context: Context) {
        val current = _uiState.value
        val missing = buildList {
            if (current.name.isBlank()) add(TripFormField.Name)
            if (current.tripDate.isBlank()) add(TripFormField.Date)
            if (current.tripTypeId.isBlank()) add(TripFormField.Type)
            if (current.climateId.isBlank()) add(TripFormField.Climate)
            if (current.luggageTypeId.isBlank()) add(TripFormField.Luggage)
        }
        if (missing.isNotEmpty()) {
            _uiState.value = current.copy(invalidFields = missing.toSet())
            messageBus.showError(missing.first().messageRes())
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val state = _uiState.value
            val trip = Trip(
                id = "",
                name = state.name,
                tripDate = state.tripDate,
                tripTypeId = state.tripTypeId,
                tripTypeName = "",
                climateId = state.climateId,
                climateName = "",
                luggageTypeId = state.luggageTypeId,
                luggageTypeName = "",
                activities = state.selectedActivities,
                items = emptyList()
            )
            createTripUseCase(trip)
                .onSuccess { created ->
                    if (created.tripDate.isNotBlank()) {
                        val date = LocalDate.parse(created.tripDate)
                        val reminderDate = date.minusDays(3)
                        val delay = reminderDate
                            .atStartOfDay(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli() - System.currentTimeMillis()

                        if (delay > 0) {
                            val data = Data.Builder()
                                .putString(TripReminderWorker.KEY_TRIP_NAME, created.name)
                                .build()
                            val request = OneTimeWorkRequestBuilder<TripReminderWorker>()
                                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                                .setInputData(data)
                                .addTag(created.id)
                                .build()
                            WorkManager.getInstance(context).enqueueUniqueWork(
                                created.id,
                                ExistingWorkPolicy.REPLACE,
                                request
                            )
                        }
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        savedTripId = created.id
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    messageBus.showError(error)
                }
        }
    }
}

private fun TripFormField.messageRes(): Int = when (this) {
    TripFormField.Name -> R.string.error_enter_trip_name
    TripFormField.Date -> R.string.error_select_trip_date
    TripFormField.Type -> R.string.error_select_trip_type
    TripFormField.Climate -> R.string.error_select_climate
    TripFormField.Luggage -> R.string.error_select_luggage
}
