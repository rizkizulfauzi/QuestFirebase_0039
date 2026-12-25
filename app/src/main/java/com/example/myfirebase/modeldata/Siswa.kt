package com.example.myfirebase.modeldata

/**
 * Dokumen siswa pada collection Firestore "siswa".
 * Field "id" dibuat dari hash id dokumen supaya stabil dan bisa dipakai
 * sebagai argumen navigasi.
 */
data class Siswa(
    val id: Long = 0,
    val nama: String = "",
    val alamat: String = "",
    val telpon: String = ""
)
