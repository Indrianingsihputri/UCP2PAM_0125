package com.example.ternakku.data.model

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val umur: Int = 0,
    val berat: Double = 0.0,
    val harga: Double = 0.0,
    val deskripsi: String? = ""
)

data class HewanListResponse(
    val message: String? = null,
    val data: List<Hewan> = emptyList()
)

data class HewanDetailResponse(
    val message: String? = null,
    val data: Hewan? = null
)