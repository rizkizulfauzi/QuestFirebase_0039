package com.example.myfirebase.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Kontrak akses data siswa di Cloud Firestore (collection "siswa").
 *
 * Semua fungsi mengembalikan hasil yang bisa diperiksa pemanggil:
 * - [postDataSiswa] mengembalikan id siswa yang baru dibuat
 * - [editSatuSiswa] dan [hapusSatuSiswa] mengembalikan true kalau dokumen ditemukan
 * Kegagalan jaringan dibiarkan dilempar sebagai exception supaya UI bisa
 * menampilkan state Error / pesan gagal, bukan seolah-olah data kosong.
 */
interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa): Long
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa): Boolean
    suspend fun hapusSatuSiswa(id: Long): Boolean
}

class FirebaseRepositorySiswa : RepositorySiswa {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> =
        collection.get().await().documents
            .map { it.toSiswa() }
            .sortedBy { it.nama.lowercase() }

    override suspend fun postDataSiswa(siswa: Siswa): Long {
        val docRef = if (siswa.id == 0L) {
            collection.document()
        } else {
            collection.document(siswa.id.toString())
        }
        val idBaru = siswa.id.takeIf { it != 0L } ?: docRef.id.hashCode().toLong()
        docRef.set(
            mapOf(
                "id" to idBaru,
                "nama" to siswa.nama,
                "alamat" to siswa.alamat,
                "telpon" to siswa.telpon
            )
        ).await()
        return idBaru
    }

    override suspend fun getSatuSiswa(id: Long): Siswa? = cariDokumen(id)?.toSiswa()

    override suspend fun editSatuSiswa(id: Long, siswa: Siswa): Boolean {
        val dokumen = cariDokumen(id) ?: return false
        dokumen.reference.set(
            mapOf(
                "id" to id,
                "nama" to siswa.nama,
                "alamat" to siswa.alamat,
                "telpon" to siswa.telpon
            )
        ).await()
        return true
    }

    override suspend fun hapusSatuSiswa(id: Long): Boolean {
        val dokumen = cariDokumen(id) ?: return false
        dokumen.reference.delete().await()
        return true
    }

    /** Dokumen siswa dicari lewat field "id" supaya data lama tetap terbaca. */
    private suspend fun cariDokumen(id: Long): DocumentSnapshot? =
        collection.whereEqualTo("id", id).get().await().documents.firstOrNull()

    private fun DocumentSnapshot.toSiswa(): Siswa = Siswa(
        id = getLong("id") ?: 0L,
        nama = getString("nama") ?: "",
        alamat = getString("alamat") ?: "",
        telpon = getString("telpon") ?: ""
    )
}
