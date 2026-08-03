package kr.ac.anu.checklist.data.model.auth

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val username: String,
    val password: String,
)

data class LoginResponse(
    @SerializedName("accessToken")
    val token: String,
)

