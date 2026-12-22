package com.example.wardrobe_client.data.repository

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton
import com.example.wardrobe_client.data.remote.error.safeCall
import com.example.wardrobe_client.data.local.dao.ReferencesDao
import com.example.wardrobe_client.data.local.entity.ReferencesEntity
import com.example.wardrobe_client.data.mapper.toDomain
import com.example.wardrobe_client.data.remote.api.ReferenceApi
import com.example.wardrobe_client.domain.model.References
import com.example.wardrobe_client.domain.repository.ReferenceRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.example.wardrobe_client.data.remote.dto.ReferencesDto
import javax.inject.Inject

@Singleton
class ReferenceRepositoryImpl @Inject constructor(
    private val referenceApi: ReferenceApi,
    private val referencesDao: ReferencesDao,
    private val json: Json
) : ReferenceRepository {

    @Volatile
    private var memoryCache: References? = null

    private val refreshScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override suspend fun getReferences(): Result<References> = safeCall {
        memoryCache ?: readFromDatabase()?.also { cached ->
            memoryCache = cached
            refreshScope.launch { runCatching { fetchFromNetwork() } }
        } ?: fetchFromNetwork()
    }

    @Volatile
    private var sessionGeneration = 0

    fun clearMemoryCache() {
        sessionGeneration++
        memoryCache = null
    }

    private suspend fun fetchFromNetwork(): References {
        val generation = sessionGeneration
        val dto = referenceApi.getReferences()
        val references = dto.toDomain()
        if (generation == sessionGeneration) {
            referencesDao.insert(ReferencesEntity(json = json.encodeToString(dto)))
            memoryCache = references
        }
        return references
    }

    private suspend fun readFromDatabase(): References? = try {
        referencesDao.getReferences()?.let { cached ->
            json.decodeFromString<ReferencesDto>(cached.json).toDomain()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
