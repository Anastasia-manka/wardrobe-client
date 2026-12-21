package com.example.wardrobe_client.data.repository

import kotlinx.coroutines.withContext
import kotlinx.coroutines.NonCancellable
import kotlin.coroutines.cancellation.CancellationException
import com.example.wardrobe_client.data.remote.error.safeCall
import com.example.wardrobe_client.data.local.dao.TripDao
import com.example.wardrobe_client.data.mapper.toDomain
import com.example.wardrobe_client.data.mapper.toEntity
import com.example.wardrobe_client.data.remote.api.TripApi
import com.example.wardrobe_client.data.remote.dto.AddTripItemRequestDto
import com.example.wardrobe_client.data.remote.dto.CreateTripRequestDto
import com.example.wardrobe_client.data.remote.dto.UpdatePackingStatusRequestDto
import com.example.wardrobe_client.domain.model.Trip
import com.example.wardrobe_client.domain.repository.TripRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class TripRepositoryImpl @Inject constructor(
    private val tripApi: TripApi,
    private val tripDao: TripDao
) : TripRepository {

    override suspend fun getTrips(): Result<List<Trip>> = safeCall {
        try {
            val trips = tripApi.getTrips()
            withContext(NonCancellable) {
                tripDao.deleteAll()
                tripDao.insertAll(trips.map { it.toEntity() })
            }
            trips.map { it.toDomain() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            getCachedTrips()
        }
    }

    override suspend fun getCachedTrips(): List<Trip> = try {
        tripDao.getAllTrips().first().map { it.toDomain() }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emptyList()
    }

    override suspend fun getTrip(id: String): Result<Trip> = safeCall {
        try {
            val trip = tripApi.getTrip(id)
            tripDao.insert(trip.toEntity())
            trip.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            tripDao.getTripById(id)?.toDomain()
                ?: throw Exception("Поездка не найдена")
        }
    }

    override suspend fun createTrip(trip: Trip): Result<Trip> = safeCall {
        val request = CreateTripRequestDto(
            name = trip.name,
            tripDate = trip.tripDate,
            tripTypeId = trip.tripTypeId,
            climateId = trip.climateId,
            luggageTypeId = trip.luggageTypeId,
            activityIds = trip.activities.map { it.id }
        )
        val created = tripApi.createTrip(request)
        tripDao.insert(created.toEntity())
        created.toDomain()
    }

    override suspend fun updateTrip(id: String, trip: Trip): Result<Trip> = safeCall {
        val request = CreateTripRequestDto(
            name = trip.name,
            tripDate = trip.tripDate,
            tripTypeId = trip.tripTypeId,
            climateId = trip.climateId,
            luggageTypeId = trip.luggageTypeId,
            activityIds = trip.activities.map { it.id }
        )
        val updated = tripApi.updateTrip(id, request)
        tripDao.insert(updated.toEntity())
        updated.toDomain()
    }

    override suspend fun deleteTrip(id: String): Result<Unit> = safeCall {
        tripApi.deleteTrip(id)
        tripDao.deleteById(id)
    }

    override suspend fun addItemToTrip(tripId: String, itemId: String): Result<Unit> = safeCall {
        tripApi.addItemToTrip(tripId, AddTripItemRequestDto(itemId))
    }

    override suspend fun updatePackingStatus(
        tripId: String,
        itemId: String,
        isPacked: Boolean
    ): Result<Unit> = safeCall {
        tripApi.updatePackingStatus(tripId, itemId, UpdatePackingStatusRequestDto(isPacked))
    }

    override suspend fun removeItemFromTrip(tripId: String, itemId: String): Result<Unit> = safeCall {
        tripApi.removeItemFromTrip(tripId, itemId)
    }
}