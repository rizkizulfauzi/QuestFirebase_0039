# QuestFirebase_0039 — Data Firebase (CRUD Siswa dengan Cloud Firestore)

Aplikasi Android Jetpack Compose untuk praktikum Firebase: mengelola data siswa
(**tambah, tampil, detail, edit, hapus**) yang tersimpan di **Cloud Firestore**
project `pam0039` (collection `siswa`).

NIM: 20240140039 · Mata kuliah Pengembangan Aplikasi Mobile

---

## Fitur

- **Home** — daftar siswa dari Firestore (diurutkan nama), tombol **+** untuk tambah,
  kartu siswa bisa di-tap untuk membuka detail, state **Loading / Error + Retry / Kosong**.
- **Tambah siswa** — form Nama, Alamat, Telpon dengan validasi (tombol Submit aktif
  hanya jika ketiga field terisi) dan pencegahan simpan ganda.
- **Detail siswa** — kartu data siswa, tombol **Edit** (FAB) dan **Hapus** dengan dialog konfirmasi.
- **Edit siswa** — form terisi otomatis dari Firestore, tombol **Edit** menyimpan perubahan.
- **Hapus siswa** — konfirmasi *Ya / Tidak*, tombol dinonaktifkan saat proses hapus berjalan.
- **Refresh otomatis** — Home dan Detail memuat ulang data lewat `LifecycleEventEffect(ON_RESUME)`
  sehingga daftar selalu segar setelah tambah/edit/hapus.
- **Penanganan error** — kegagalan jaringan / Firestore ditampilkan sebagai dialog pesan
  (`DialogPesanError`) atau state Error, tidak lagi diam-diam menampilkan data kosong.

## Teknologi

| Komponen | Versi / Keterangan |
|---|---|
| Bahasa & UI | Kotlin, Jetpack Compose (Material 3) |
| Navigasi | Navigation Compose (route `home`, `item_entry`, `detail_siswa/{idSiswa}`, `item_edit/{idSiswa}`) |
| State | ViewModel + `mutableStateOf`, factory `PenyediaViewModel` |
| Backend | Cloud Firestore (`firebase-bom 33.1.2`, `kotlinx-coroutines-play-services`) |
| Build | AGP 9.4.1, Kotlin 2.2.10, compileSdk 37, minSdk 24 |
| Test | JUnit4 — 6 unit test validasi form (`ValidasiSiswaTest`) |

## Struktur project

```
app/src/main/java/com/example/myfirebase/
├── MainActivity.kt                  # entry point Compose (tipis)
├── modeldata/
│   ├── Siswa.kt                     # model dokumen Firestore
│   ├── UiStateSiswa.kt              # DetailSiswa, UIStateSiswa, mapper
│   └── ValidasiSiswa.kt             # aturan validasi form (fungsi murni)
├── repositori/
│   ├── ContainerApp.kt              # Application + container manual DI
│   └── RepositorySiswa.kt           # FirebaseRepositorySiswa (CRUD Firestore)
├── view/
│   ├── HalamanHome.kt               # HomeScreen, HomeBody, DaftarSiswa, ItemSiswa
│   ├── HalamanEntry.kt              # EntrySiswaScreen, EntrySiswaBody, FormTambahSiswa
│   ├── HalamanDetail.kt             # DetailSiswaScreen, BodyDetailSiswa, dialog hapus
│   ├── HalamanEdit.kt               # EditSiswaScreen
│   ├── DialogPesanError.kt          # dialog pesan kegagalan operasi
│   ├── SiswaTopAppBar.kt            # top app bar bersama
│   ├── controllNavigasi/PetaNavigasi.kt  # NavHost + route
│   └── route/                       # DestinasiHome/Entry/Detail/Edit
└── viewmodel/
    ├── HomeViewModel.kt             # daftar siswa (Loading/Success/Error)
    ├── EntryViewModel.kt            # form tambah + simpan
    ├── DetailViewModel.kt           # detail + hapus
    ├── EditViewModel.kt             # form edit + update
    └── PenyediaViewModel.kt         # factory semua ViewModel
```

Detail struktur data & aturan Firestore: [`docs/FIRESTORE.md`](docs/FIRESTORE.md).

## Cara menjalankan

1. Pastikan project Firebase `pam0039` memiliki Cloud Firestore dengan collection `siswa`
   (mode test) dan file `app/google-services.json` sudah sesuai package `com.example.myfirebase`.
2. Buka project di Android Studio, lalu jalankan pada emulator/perangkat dengan koneksi internet.
3. Atau lewat terminal:

```bash
./gradlew assembleDebug          # build APK debug
./gradlew installDebug           # pasang ke emulator/perangkat
./gradlew testDebugUnitTest      # jalankan unit test validasi
```

## Screenshot semua operasi

Semua screenshot diambil dari aplikasi yang berjalan di emulator Pixel 9 Pro XL
(API 37) dan terhubung ke Cloud Firestore project `pam0039`.

### 1. Home — daftar siswa dari Firestore

![Home awal](docs/screenshots/01-home-awal.png)

### 2. Form tambah siswa (kosong)

![Form tambah kosong](docs/screenshots/02-form-tambah-kosong.png)

### 3. Form tambah siswa (terisi)

![Form tambah terisi](docs/screenshots/03-form-tambah-terisi.png)

### 4. Home setelah tambah data

![Home setelah tambah](docs/screenshots/04-home-setelah-tambah.png)

### 5. Detail siswa

![Detail siswa](docs/screenshots/05-detail-siswa.png)

### 6. Form edit (data terisi otomatis)

![Form edit](docs/screenshots/06-form-edit.png)

### 7. Form edit (alamat diubah menjadi Sleman)

![Form edit diubah](docs/screenshots/07-form-edit-diubah.png)

### 8. Detail setelah edit (data ter-refresh)

![Detail setelah edit](docs/screenshots/08-detail-setelah-edit.png)

### 9. Dialog konfirmasi hapus

![Dialog hapus](docs/screenshots/09-dialog-hapus.png)

### 10. Home setelah hapus data

![Home setelah hapus](docs/screenshots/10-home-setelah-hapus.png)

## Hasil pengujian manual (emulator + Firestore nyata)

| No | Operasi | Langkah | Hasil |
|----|---------|---------|-------|
| 1 | Baca daftar | Buka aplikasi | Daftar siswa dari Firestore tampil (Asep Jogjis, Budi Kurniiawan) — **OK** |
| 2 | Tambah | Home → **+** → isi Nama/Alamat/Telpon → **Submit** | Data "Rizki Zulfauzi / Bantul / 081234567890" tersimpan dan muncul di Home — **OK** |
| 3 | Detail | Tap kartu siswa | Layar Detail menampilkan Nama, Alamat, Telpon sesuai data — **OK** |
| 4 | Edit | Detail → FAB **Edit** → ubah Alamat "Bantul" → "Sleman" → **Edit** | Data berubah, Detail ter-refresh menampilkan "Sleman" — **OK** |
| 5 | Hapus | Detail → **Hapus** → **Ya** | Data terhapus, Home kembali menampilkan 2 data awal — **OK** |
| 6 | Validasi | Submit dengan field kosong | Tombol Submit nonaktif dan muncul "* Wajib diisi" — **OK** |

Verifikasi unit test:

```
./gradlew testDebugUnitTest
ValidasiSiswaTest: tests="6" failures="0" errors="0"
BUILD SUCCESSFUL
```

## Praktikum sebelumnya (dokumentasi awal)

Screenshot dari praktikum Firebase sebelumnya yang sudah ada di repository:

### Halaman Home Kosong
<img width="442" height="885" alt="image" src="https://github.com/user-attachments/assets/df6df841-bd22-49b3-ab1a-237475ac60ec" />

### Halaman Form Tambah Siswa
<img width="410" height="837" alt="image" src="https://github.com/user-attachments/assets/ec1a82d8-60d1-43ff-b745-bbaf1d8283ed" />

### Halaman Home (2 Data)
<img width="396" height="845" alt="image" src="https://github.com/user-attachments/assets/9c45cc51-6a76-4c3b-a725-dbb3793efcf3" />

### Halaman Detail Siswa
<img width="386" height="825" alt="image" src="https://github.com/user-attachments/assets/051a5904-0aca-4466-aaa9-748601c33487" />

### Halaman Edit
<img width="377" height="838" alt="image" src="https://github.com/user-attachments/assets/09e9e2ef-895f-4879-8c34-b27d8d9ad59b" />

### Hapus Data
<img width="401" height="856" alt="image" src="https://github.com/user-attachments/assets/8a02c86d-3a8a-4c74-94e9-6a43b8dfa85c" />
