package com.example.wardrobe_client.data.repository

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.coroutines.flow.first
import com.example.wardrobe_client.data.remote.dto.ProfileDto
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.core.DataStore
import com.example.wardrobe_client.data.remote.error.safeCall
import com.example.wardrobe_client.data.remote.api.ProfileApi
import com.example.wardrobe_client.data.remote.dto.UpdateProfileRequestDto
import com.example.wardrobe_client.domain.model.User
import com.example.wardrobe_client.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi,
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) : ProfileRepository {

    companion object {
        private val PROFILE_KEY = stringPreferencesKey("profile_cache")
    }

    override suspend fun getProfile(): Result<User> = safeCall {
        try {
            val dto = profileApi.getProfile()
            saveToCache(dto)
            dto.toUser()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            getCachedProfile() ?: throw e
        }
    }

    override suspend fun getCachedProfile(): User? = try {
        dataStore.data.first()[PROFILE_KEY]
            ?.let { json.decodeFromString<ProfileDto>(it).toUser() }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    override suspend fun updateProfile(name: String, gender: String): Result<User> = safeCall {
        val dto = profileApi.updateProfile(UpdateProfileRequestDto(name, gender))
        saveToCache(dto)
        dto.toUser()
    }

    private suspend fun saveToCache(dto: ProfileDto) {
        dataStore.edit { it[PROFILE_KEY] = json.encodeToString(dto) }
    }

    private fun ProfileDto.toUser(): User = User(
        id = id,
        email = email,
        name = name,
        gender = gender
    )
}
