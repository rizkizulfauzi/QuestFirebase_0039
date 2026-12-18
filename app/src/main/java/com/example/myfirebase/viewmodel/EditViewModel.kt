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

    private val idSiswa: Long? =
        savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toLongOrNull()

    init {
        if (idSiswa != null) viewModelScope.launch {
            val siswa = try {
                repositorySiswa.getSatuSiswa(idSiswa)
            } catch (e: Exception) {
                null
            }
            if (siswa != null) {
                uiStateSiswa = siswa.toUiStateSiswa(true)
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
            repositorySiswa.editSatuSiswa(idSiswa, uiStateSiswa.detailSiswa.toDataSiswa())
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            uiStateSiswa = uiStateSiswa.copy(isEntryValid = true)
            false
        } finally {
            sedangMenyimpan = false
        }
    }
}