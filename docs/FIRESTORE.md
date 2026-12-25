# Struktur Data Firestore

Project Firebase: `pam0039` (lihat `app/google-services.json`).
Semua data siswa disimpan pada satu collection: **`siswa`**.

## Collection `siswa`

| Field    | Tipe   | Keterangan                                                        |
|----------|--------|-------------------------------------------------------------------|
| `id`     | number | Id siswa (Long). Untuk data baru diambil dari `hashCode()` id dokumen Firestore, dipakai juga sebagai argumen navigasi `idSiswa`. |
| `nama`   | string | Nama siswa (wajib)                                                |
| `alamat` | string | Alamat siswa (wajib)                                              |
| `telpon` | string | Nomor telepon siswa (wajib)                                       |

Contoh dokumen:

```json
{
  "id": 987654321,
  "nama": "Rizki Zulfauzi",
  "alamat": "Bantul",
  "telpon": "081234567890"
}
```

## Pemetaan operasi aplikasi ke Firestore

| Operasi di aplikasi          | Fungsi repository              | Query Firestore                                   |
|------------------------------|--------------------------------|---------------------------------------------------|
| Tampil daftar siswa (Home)   | `getDataSiswa()`               | `collection("siswa").get()` lalu diurutkan nama   |
| Tambah siswa (Entry)         | `postDataSiswa(siswa)`         | `collection("siswa").document().set(data)`        |
| Detail siswa                 | `getSatuSiswa(id)`             | `whereEqualTo("id", id).get()`                    |
| Edit siswa                   | `editSatuSiswa(id, siswa)`     | `whereEqualTo("id", id)` lalu `document(id).set()`|
| Hapus siswa                  | `hapusSatuSiswa(id)`           | `whereEqualTo("id", id)` lalu `document(id).delete()` |

Pencarian dokumen memakai field `id` (bukan nama dokumen) supaya data lama yang
dibuat dengan id dokumen acak tetap bisa dibaca, diedit, dan dihapus.

## Aturan keamanan (Firestore Rules) untuk praktikum

Mode *test* membuka akses baca/tulis selama masa praktikum. Untuk produksi,
batasi ke pengguna yang sudah login.

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /siswa/{document} {
      allow read, write: if true; // praktikum / mode test
    }
  }
}
```

## Catatan penting

- Aplikasi membutuhkan koneksi internet; kegagalan jaringan ditampilkan sebagai
  state **Error** dengan tombol **Retry** di Home, atau dialog pesan gagal pada
  operasi tambah / edit / hapus.
- `getDataSiswa()` tidak lagi menelan exception: error dilempar ke ViewModel
  supaya UI tidak menampilkan daftar kosong palsu.
