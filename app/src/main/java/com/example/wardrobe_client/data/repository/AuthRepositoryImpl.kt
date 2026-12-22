package com.example.wardrobe_client.data.repository

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.example.wardrobe_client.data.local.WardrobeDatabase
import retrofit2.HttpException
import com.example.wardrobe_client.domain.model.AppError
import com.example.wardrobe_client.data.remote.error.safeCall
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.wardrobe_client.data.remote.api.AuthApi
import com.example.wardrobe_client.data.remote.dto.LoginRequestDto
import com.example.wardrobe_client.data.remote.dto.RegisterRequestDto
import com.example.wardrobe_client.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val dataStore: DataStore<Preferences>,
    private val database: WardrobeDatabase,
    private val referenceRepository: ReferenceRepositoryImpl
) : AuthRepository {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val INVALID_CREDENTIALS_CODES = setOf(400, 401, 403, 404)
        private val EMAIL_TAKEN_MARKERS = listOf("exist", "already", "taken", "занят", "существ", "зарегистр")
    }

    override suspend fun register(
        email: String,
        name: String,
        gender: String,
        password: String
    ): Result<String> = safeCall {
        val token = try {
            authApi.register(RegisterRequestDto(email, name, gender, password)).token
        } catch (e: HttpException) {
            throw if (e.isEmailTaken()) AppError.EmailTaken else e
        }
        clearSession()
        token
    }

    override suspend fun login(email: String, password: String): Result<String> = safeCall {
        val token = try {
            authApi.login(LoginRequestDto(email, password)).token
        } catch (e: HttpException) {
            throw if (e.code() in INVALID_CREDENTIALS_CODES) AppError.InvalidCredentials else e
        }
        clearSession()
        token
    }

    private fun HttpException.isEmailTaken(): Boolean {
        if (code() == 409) return true
        if (code() != 400) return false
        val body = response()?.errorBody()?.string().orEmpty().lowercase()
        return EMAIL_TAKEN_MARKERS.any { it in body }
    }

    override suspend fun deleteAccount(): Result<Unit> = safeCall {
        authApi.deleteAccount()
    }

    override suspend fun saveToken(token: String) {
        dataStore.edit { it[TOKEN_KEY] = token }
    }

    override suspend fun getToken(): String? {
        return dataStore.data.map { it[TOKEN_KEY] }.first()
    }

    override suspend fun clearToken() {
        dataStore.edit { it.remove(TOKEN_KEY) }
    }

    override suspend fun clearSession() {
        withContext(NonCancellable) {
            dataStore.edit { it.clear() }
            referenceRepository.clearMemoryCache()
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
        }
    }
}
