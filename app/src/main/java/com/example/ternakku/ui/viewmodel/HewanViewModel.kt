// COMMIT 14: feat(vm): create HewanViewModel for cruds, search, and 401 session check
package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.UnauthorizedException
import kotlinx.coroutines.launch

sealed interface HewanListUiState {
    object Loading : HewanListUiState
    data class Success(val hewanList: List<Hewan>) : HewanListUiState
    data class Error(val message: String) : HewanListUiState
}

sealed interface HewanDetailUiState {
    object Loading : HewanDetailUiState
    data class Success(val hewan: Hewan) : HewanDetailUiState
    data class Error(val message: String) : HewanDetailUiState
}

class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    var listUiState: HewanListUiState by mutableStateOf(HewanListUiState.Loading)
        private set

    var detailUiState: HewanDetailUiState by mutableStateOf(HewanDetailUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var actionMessage by mutableStateOf<String?>(null)
        private set

    var isUnauthorized by mutableStateOf(false)
        private set

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        loadHewan(newQuery)
    }

    fun loadHewan(query: String = searchQuery) {
        viewModelScope.launch {
            listUiState = HewanListUiState.Loading
            val result = hewanRepository.getAllHewan(query)
            listUiState = result.fold(
                onSuccess = { HewanListUiState.Success(it) },
                onFailure = { error ->
                    if (error is UnauthorizedException) isUnauthorized = true
                    HewanListUiState.Error(error.message ?: "Gagal memuat katalog")
                }
            )
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            detailUiState = HewanDetailUiState.Loading
            val result = hewanRepository.getHewanById(id)
            detailUiState = result.fold(
                onSuccess = { HewanDetailUiState.Success(it) },
                onFailure = { error ->
                    if (error is UnauthorizedException) isUnauthorized = true
                    HewanDetailUiState.Error(error.message ?: "Gagal memuat detail")
                }
            )
        }
    }

    fun saveHewan(id: Int?, hewan: Hewan, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            actionMessage = null
            val result = if (id == null) {
                hewanRepository.createHewan(hewan)
            } else {
                hewanRepository.updateHewan(id, hewan)
            }
            isSubmitting = false
            result.fold(
                onSuccess = {
                    loadHewan()
                    onSuccess()
                },
                onFailure = { error ->
                    if (error is UnauthorizedException) isUnauthorized = true
                    actionMessage = error.message ?: "Gagal menyimpan data"
                }
            )
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            val result = hewanRepository.deleteHewan(id)
            isSubmitting = false
            result.fold(
                onSuccess = {
                    loadHewan()
                    onSuccess()
                },
                onFailure = { error ->
                    if (error is UnauthorizedException) isUnauthorized = true
                    actionMessage = error.message ?: "Gagal menghapus data"
                }
            )
        }
    }

    fun clearMessage() {
        actionMessage = null
    }

    fun acknowledgeUnauthorized() {
        isUnauthorized = false
    }
}