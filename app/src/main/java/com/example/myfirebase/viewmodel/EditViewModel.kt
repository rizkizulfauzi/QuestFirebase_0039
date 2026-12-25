package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.DetailSiswa
import com.example.myfirebase.modeldata.UIStateSiswa
import com.example.myfirebase.modeldata.toDataSiswa
import com.example.myfirebase.modeldata.toUiStateSiswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    /* Pesan kegagalan terakhir, ditampilkan sebagai dialog di layar edit */
    var pesanError by mutableStateOf<String?>(null)
        private set

    fun clearPesanError() {
        pesanError = null
    }

    private val idSiswa: Long? =
        savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toLongOrNull()

    init {
        if (idSiswa == null) {
            pesanError = "Id siswa tidak valid"
        } else {
            viewModelScope.launch {
                try {
                    val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                    if (siswa != null) {
                        uiStateSiswa = siswa.toUiStateSiswa(true)
                    } else {
                        pesanError = "Data siswa tidak ditemukan di Firestore"
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("Gagal ambil data siswa : ${e.message}")
                    pesanError = "Gagal memuat data: ${e.message}"
                }
            }
        }
    }

    /* Fungsi untuk memvalidasi input */
    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    /* Fungsi untuk menyimpan perubahan data. Mengembalikan true kalau berhasil */
    private var sedangMenyimpan = false

    suspend fun editSatuSiswa(): Boolean {
        // Cegah penyimpanan dobel kalau tombol ditekan berkali-kali
        if (sedangMenyimpan || idSiswa == null || !validasiInput()) return false
        sedangMenyimpan = true
        uiStateSiswa = uiStateSiswa.copy(isEntryValid = false)
        return try {
            val berhasil = repositorySiswa.editSatuSiswa(idSiswa, uiStateSiswa.detailSiswa.toDataSiswa())
            if (!berhasil) {
                pesanError = "Data siswa tidak ditemukan di Firestore"
                uiStateSiswa = uiStateSiswa.copy(isEntryValid = true)
            }
            berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Gagal simpan perubahan : ${e.message}")
            pesanError = "Gagal menyimpan perubahan: ${e.message}"
            uiStateSiswa = uiStateSiswa.copy(isEntryValid = true)
            false
        } finally {
            sedangMenyimpan = false
        }
    }
}