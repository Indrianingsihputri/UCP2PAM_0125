// COMMIT 12: feat(repo): create HewanRepository for cruds and authorization handling
package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.ApiService

class UnauthorizedException(message: String = "Sesi berakhir, silakan login ulang") : Exception(message)

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(search: String? = null): Result<List<Hewan>> {
        return try {
            val query = search?.takeIf { it.isNotBlank() }
            val response = apiService.getAllHewan(query)
            when {
                response.isSuccessful -> Result.success(response.body()?.data ?: emptyList())
                response.code() == 401 || response.code() == 403 -> Result.failure(UnauthorizedException())
                else -> Result.failure(Exception("Gagal memuat data (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            when {
                response.isSuccessful -> {
                    val data = response.body()?.data
                    if (data != null) Result.success(data)
                    else Result.failure(Exception("Data hewan tidak ditemukan"))
                }
                response.code() == 401 || response.code() == 403 -> Result.failure(UnauthorizedException())
                else -> Result.failure(Exception("Gagal memuat detail (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createHewan(hewan: Hewan): Result<Unit> {
        return try {
            val response = apiService.createHewan(hewan)
            when {
                response.isSuccessful -> Result.success(Unit)
                response.code() == 401 || response.code() == 403 -> Result.failure(UnauthorizedException())
                else -> Result.failure(Exception("Gagal menambah hewan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateHewan(id: Int, hewan: Hewan): Result<Unit> {
        return try {
            val response = apiService.updateHewan(id, hewan)
            when {
                response.isSuccessful -> Result.success(Unit)
                response.code() == 401 || response.code() == 403 -> Result.failure(UnauthorizedException())
                else -> Result.failure(Exception("Gagal memperbarui hewan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHewan(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteHewan(id)
            when {
                response.isSuccessful -> Result.success(Unit)
                response.code() == 401 || response.code() == 403 -> Result.failure(UnauthorizedException())
                else -> Result.failure(Exception("Gagal menghapus hewan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}