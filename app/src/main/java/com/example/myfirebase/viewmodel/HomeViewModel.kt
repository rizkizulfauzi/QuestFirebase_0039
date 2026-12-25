package com.example.myfirebase.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiSiswa {
    data class Success(val siswa: List<Siswa> = listOf()) : StatusUiSiswa
    object Error : StatusUiSiswa
    object Loading : StatusUiSiswa
}
class HomeViewModel(private val repositorySiswa: RepositorySiswa): ViewModel() {
    var statusUiSiswa: StatusUiSiswa by mutableStateOf(StatusUiSiswa.Loading)
        private set

    private var tugasMemuat: Job? = null

    init{
        loadSiswa()
    }

    /* Satu permintaan saja dalam satu waktu supaya daftar tidak berkedip
       ketika init dan LifecycleEventEffect ON_RESUME memanggil load bersamaan */
    fun loadSiswa(){
        if (tugasMemuat?.isActive == true) return
        tugasMemuat = viewModelScope.launch {
            statusUiSiswa = StatusUiSiswa.Loading
            statusUiSiswa = try {
                StatusUiSiswa.Success(repositorySiswa.getDataSiswa())
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException){
                println("Koneksi bermasalah saat memuat data siswa : ${e.message}")
                StatusUiSiswa.Error
            } catch (e: Exception){
                println("Gagal memuat data siswa : ${e.message}")
                StatusUiSiswa.Error
            }
        }
    }

}