// COMMIT 13: feat(vm): create AuthViewModel with ui state and logout handler
package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var authUiState: AuthUiState by mutableStateOf(AuthUiState.Idle)
        private set

    val isLoggedIn = authRepository.isLoggedIn

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            authUiState = AuthUiState.Error("Username dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            authUiState = AuthUiState.Loading
            val result = authRepository.login(username.trim(), password)
            authUiState = result.fold(
                onSuccess = { AuthUiState.Success },
                onFailure = { AuthUiState.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }

    fun resetState() {
        authUiState = AuthUiState.Idle
    }

    fun logout(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.logout()
            authUiState = AuthUiState.Idle
            onComplete()
        }
    }
}