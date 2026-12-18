package com.example.wardrobe_client.di


import com.example.wardrobe_client.data.session.SessionRepositoryImpl
import androidx.datastore.preferences.core.edit
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val sessionRepository: SessionRepositoryImpl
) : Interceptor {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val AUTH_PATHS = listOf("auth/login", "auth/register")
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            dataStore.data.map { it[TOKEN_KEY] }.first()
        }
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        val response = chain.proceed(request)
        val path = request.url.encodedPath
        if (response.code == 401 && token != null && AUTH_PATHS.none { path.endsWith(it) }) {
            runBlocking {
                dataStore.edit { it.remove(TOKEN_KEY) }
            }
            sessionRepository.notifySessionExpired()
        }
        return response
    }
}