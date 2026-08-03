package kr.ac.anu.checklist.data.repository

import android.content.Context
import kr.ac.anu.checklist.data.local.TokenDataStore
import kr.ac.anu.checklist.data.model.auth.LoginRequest
import kr.ac.anu.checklist.data.model.auth.RegisterRequest
import kr.ac.anu.checklist.data.model.auth.RegisterResponse
import kr.ac.anu.checklist.data.remote.RetrofitClient

class AuthRepository(
    context: Context,
) {
    private val authApi = RetrofitClient.authApi
    private val tokenDataStore = TokenDataStore(context)

    suspend fun login(
        username: String,
        password: String,
    ) {
        val response = authApi.login(
            LoginRequest(
                username = username,
                password = password,
            ),
        )

        tokenDataStore.saveToken(response.token)
    }

    suspend fun register(
        username: String,
        password: String,
        name: String,
        affiliation: String,
        position: String,
    ): RegisterResponse {
        return authApi.register(
            RegisterRequest(
                username = username,
                password = password,
                name = name,
                affiliation = affiliation,
                position = position,
            ),
        )
    }
}