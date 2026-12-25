package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satusiswa: Siswa) : StatusUIDetail
    object Error : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa: Long? =
        savedStateHandle.get<String>(DestinasiDetail.itemIdArg)?.toLongOrNull()

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    /* Pesan kegagalan terakhir, ditampilkan sebagai dialog di layar detail */
    var pesanError by mutableStateOf<String?>(null)
        private set

    fun clearPesanError() {
        pesanError = null
    }

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                val siswa = idSiswa?.let { repositorySiswa.getSatuSiswa(it) }
                if (siswa != null) StatusUIDetail.Success(siswa) else StatusUIDetail.Error
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Gagal baca detail siswa : ${e.message}")
                StatusUIDetail.Error
            }
        }
    }

    /* Fungsi untuk menghapus data siswa. Mengembalikan true kalau berhasil */
    var sedangMenghapus by mutableStateOf(false)
        private set

    suspend fun hapusSatuSiswa(): Boolean {
        if (sedangMenghapus || idSiswa == null) return false
        sedangMenghapus = true
        return try {
            val terhapus = repositorySiswa.hapusSatuSiswa(idSiswa)
            if (!terhapus) {
                pesanError = "Data siswa tidak ditemukan di Firestore"
            }
            terhapus
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Gagal hapus siswa : ${e.message}")
            pesanError = "Gagal menghapus data: ${e.message}"
            false
        } finally {
            sedangMenghapus = false
        }
    }
}