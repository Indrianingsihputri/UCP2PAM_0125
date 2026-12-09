// COMMIT 11: feat(repo): create AuthRepository for authentication and jwt storage
package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val isLoggedIn: Flow<Boolean> = tokenManager.tokenFlow.map { !it.isNullOrBlank() }

    suspend fun login(username: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(username = username, password = password))
            if (response.isSuccessful) {
                val token = response.body()?.extractToken()
                if (!token.isNullOrBlank()) {
                    tokenManager.saveToken(token)
                    Result.success(token)
                } else {
                    Result.failure(Exception("Token JWT tidak ditemukan pada respons server"))
                }
            } else {
                Result.failure(Exception("Login gagal (${response.code()}): Periksa akun Anda"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }
}