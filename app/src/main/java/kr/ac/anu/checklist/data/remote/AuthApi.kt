package kr.ac.anu.checklist.data.remote

import kr.ac.anu.checklist.data.model.auth.LoginRequest
import kr.ac.anu.checklist.data.model.auth.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse
}