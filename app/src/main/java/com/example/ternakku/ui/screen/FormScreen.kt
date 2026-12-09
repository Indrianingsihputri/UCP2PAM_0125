// COMMIT 18: feat(ui): create FormScreen for adding and updating hewan data
package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.viewmodel.HewanDetailUiState
import com.example.ternakku.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var umur by remember { mutableStateOf("") }
    var berat by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.clearMessage()
        if (hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        }
    }

    val detailState = hewanViewModel.detailUiState
    LaunchedEffect(detailState, isEditMode) {
        if (isEditMode && detailState is HewanDetailUiState.Success && !isInitialized) {
            val h = detailState.hewan
            nama = h.nama
            jenis = h.jenis
            umur = h.umur.toString()
            berat = h.berat.toString()
            harga = h.harga.toLong().toString()
            deskripsi = h.deskripsi ?: ""
            isInitialized = true
        }
    }

    val isFormValid = nama.isNotBlank() && jenis.isNotBlank() &&
            umur.toIntOrNull() != null && berat.toDoubleOrNull() != null && harga.toDoubleOrNull() != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Baru") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan (contoh: Sapi Limosin)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis Hewan (contoh: Sapi / Kambing)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = umur,
                onValueChange = { umur = it },
                label = { Text("Umur (bulan)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = berat,
                onValueChange = { berat = it },
                label = { Text("Berat (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi (Opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            hewanViewModel.actionMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val hewanPayload = Hewan(
                        id = hewanId ?: 0,
                        nama = nama.trim(),
                        jenis = jenis.trim(),
                        umur = umur.toIntOrNull() ?: 0,
                        berat = berat.toDoubleOrNull() ?: 0.0,
                        harga = harga.toDoubleOrNull() ?: 0.0,
                        deskripsi = deskripsi.trim()
                    )
                    hewanViewModel.saveHewan(hewanId, hewanPayload) {
                        onNavigateBack()
                    }
                },
                enabled = isFormValid && !hewanViewModel.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (hewanViewModel.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan Data")
                }
            }
        }
    }
}