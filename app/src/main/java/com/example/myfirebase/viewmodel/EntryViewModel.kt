package com.example.myfirebase.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.example.myfirebase.modeldata.DetailSiswa
import com.example.myfirebase.modeldata.UIStateSiswa
import com.example.myfirebase.modeldata.toDataSiswa
import com.example.myfirebase.repositori.RepositorySiswa
import kotlinx.coroutines.CancellationException

class EntryViewModel(private val repositorySiswa: RepositorySiswa): ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    /* Pesan kegagalan terakhir, ditampilkan sebagai dialog di layar tambah */
    var pesanError by mutableStateOf<String?>(null)
        private set

    fun clearPesanError() {
        pesanError = null
    }

    /* Mencegah data tersimpan dua kali kalau tombol ditekan berulang */
    private var sedangMenyimpan = false

    /* Fungsi untuk memvalidasi input */
    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa ): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    /* Fungsi untuk menyimpan data yang di-entry. Mengembalikan true kalau berhasil */
    suspend fun addSiswa(): Boolean {
        if (sedangMenyimpan || !validasiInput()) return false
        sedangMenyimpan = true
        return try {
            repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Gagal tambah data : ${e.message}")
            pesanError = "Gagal menambah data: ${e.message}"
            false
        } finally {
            sedangMenyimpan = false
        }
    }
}