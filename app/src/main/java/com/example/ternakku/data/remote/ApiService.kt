package com.example.ternakku.data.remote

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanDetailResponse
import com.example.ternakku.data.model.HewanListResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // COMMIT 9: feat(api): define authentication endpoint in ApiService
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // COMMIT 10: feat(api): define hewan cruds endpoints in ApiService
    @GET("api/v1/hewan")
    suspend fun getAllHewan(@Query("search") search: String? = null): Response<HewanListResponse>

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body hewan: Hewan): Response<HewanDetailResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body hewan: Hewan): Response<HewanDetailResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<Void>
}