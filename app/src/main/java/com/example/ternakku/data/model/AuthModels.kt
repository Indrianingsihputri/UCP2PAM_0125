package com.example.ternakku.data.model

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val data: TokenData? = null
) {
    fun extractToken(): String? = token ?: data?.token
}

data class TokenData(
    val token: String? = null
)