package com.example.myfirebase.modeldata

/**
 * Aturan validasi form siswa yang dipakai layar tambah maupun edit.
 * Dibuat sebagai fungsi murni supaya mudah diuji lewat unit test.
 */
fun DetailSiswa.isValid(): Boolean =
    nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()

fun UIStateSiswa.denganValidasi(): UIStateSiswa =
    copy(isEntryValid = detailSiswa.isValid())
