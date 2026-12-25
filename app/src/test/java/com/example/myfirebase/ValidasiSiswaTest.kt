package com.example.myfirebase

import com.example.myfirebase.modeldata.DetailSiswa
import com.example.myfirebase.modeldata.UIStateSiswa
import com.example.myfirebase.modeldata.denganValidasi
import com.example.myfirebase.modeldata.isValid
import com.example.myfirebase.modeldata.toDataSiswa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test aturan validasi form siswa (fungsi murni, tanpa Android/Firebase).
 */
class ValidasiSiswaTest {

    private val formLengkap = DetailSiswa(
        id = 10L,
        nama = "Rizki Zulfauzi",
        alamat = "Bantul",
        telpon = "081234567890"
    )

    @Test
    fun formLengkap_dianggapValid() {
        assertTrue(formLengkap.isValid())
    }

    @Test
    fun namaKosong_tidakValid() {
        assertFalse(formLengkap.copy(nama = "").isValid())
    }

    @Test
    fun alamatHanyaSpasi_tidakValid() {
        assertFalse(formLengkap.copy(alamat = "   ").isValid())
    }

    @Test
    fun telponKosong_tidakValid() {
        assertFalse(formLengkap.copy(telpon = "").isValid())
    }

    @Test
    fun denganValidasi_mengisiFlagIsEntryValid() {
        val state = UIStateSiswa(detailSiswa = formLengkap).denganValidasi()
        assertTrue(state.isEntryValid)

        val stateKosong = UIStateSiswa().denganValidasi()
        assertFalse(stateKosong.isEntryValid)
    }

    @Test
    fun pemetaanKeModelSiswa_mempertahankanSemuaField() {
        val siswa = formLengkap.toDataSiswa()
        assertEquals(10L, siswa.id)
        assertEquals("Rizki Zulfauzi", siswa.nama)
        assertEquals("Bantul", siswa.alamat)
        assertEquals("081234567890", siswa.telpon)
    }
}
