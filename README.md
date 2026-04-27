# Daily Task Manager

<p align="center">
  <b>Daily Task Manager</b><br>
  Aplikasi pengelola tugas harian berbasis <b>Kotlin</b>, <b>Jetpack Compose</b>, <b>Material Design 3</b>, dan <b>Room Database</b>.
</p>

<p align="center">
  <img src="./screenshot/list_task.jpg" alt="Daily Task Manager Preview" width="260"/>
</p>

---

## 0. Data Kelompok

| NRP        | Nama                         | Kelas |
|------------|------------------------------|-------|
| 5025231187 | Dapunta Adyapaksi Ratyanasja | PPB C |
| 5025231095 | Sayyid Daffa ' Al Mubarok    | PPB C |

## 1. Informasi Project

| Keterangan | Detail |
|---|---|
| Nama Aplikasi | Daily Task Manager |
| Jenis Aplikasi | To Do List / Task Manager |
| Platform | Android |
| Bahasa | Kotlin |
| UI Framework | Jetpack Compose |
| Design System | Material Design 3 |
| Database Lokal | Room Database |
| Arsitektur | MVVM sederhana dengan Repository Pattern |
| Target Penggunaan | Real device Android, bukan hanya preview Android Studio |

---

## 2. Link Penting

> Ganti bagian placeholder di bawah ini dengan link final milik project.

| Kebutuhan | Link                                                                |
|---|---------------------------------------------------------------------|
| Repository GitHub | [Daily Task Manager](https://github.com/Dapunta/Daily-Task-Manager) |
| File APK | [Download APK](./app/build/outputs/apk/debug/app-debug.apk)         |
| Demo YouTube | [Video Demo YouTube]()                                              |

---

## 3. Latar Belakang

Daily Task Manager dibuat sebagai project Mobile Programming dengan tujuan membangun aplikasi pengelola tugas harian yang dapat digunakan langsung pada perangkat Android asli. Aplikasi ini tidak hanya menampilkan antarmuka statis, tetapi sudah memiliki penyimpanan data lokal, navigasi antar halaman, fitur pencarian, filter, sorting, serta pengelolaan status task secara otomatis.

Project ini dikembangkan menggunakan Kotlin dan Jetpack Compose agar UI dapat dibuat secara deklaratif, responsif, dan sesuai dengan pendekatan modern Android development. Untuk penyimpanan data, aplikasi menggunakan Room Database agar data task tetap tersimpan walaupun aplikasi ditutup dan dibuka kembali.

---

## 4. Requirement Utama

Berdasarkan requirement minimal tugas, aplikasi harus memiliki fitur berikut:

| Requirement | Implementasi |
|---|---|
| Input tugas dengan tanggal dan waktu deadline | Tersedia pada halaman Create Task dan Task Detail |
| Checkbox status tugas | Tersedia pada setiap task card di halaman utama |
| Penyortiran berdasarkan deadline atau status | Tersedia melalui Filter & Sort |
| UI intuitif dan responsive | Menggunakan Jetpack Compose dan Material Design 3 |
| Aplikasi berjalan di real device | Project dapat dibuild menjadi APK dan di-install ke HP Android |

---

## 5. Fitur Aplikasi

### 5.1 Landing / Front Page

Halaman utama menampilkan seluruh daftar task yang tersimpan di database lokal. Halaman ini menjadi pusat kontrol aplikasi.

Fitur pada halaman utama:

- Menampilkan seluruh task.
- Menampilkan jumlah task yang sedang terlihat dan total task.
- Search task berdasarkan judul atau deskripsi.
- Filter berdasarkan status.
- Filter berdasarkan priority.
- Sorting berdasarkan judul, created time, due time, dan finished time.
- Sorting ascending atau descending.
- Reset filter ke kondisi default.
- Checkbox untuk menandai task sebagai selesai.
- Floating Action Button untuk membuat task baru.
- Card task berwarna sesuai status task.

Default filter dan sorting:

| Bagian | Default |
|---|---|
| Search | Kosong |
| Status | Semua status aktif |
| Priority | Semua priority aktif |
| Sorting | Due time |
| Order | Ascending |

---

### 5.2 Create Task Page

Halaman ini digunakan untuk membuat task baru.

Field yang tersedia:

| Field | Keterangan |
|---|---|
| Judul | Wajib diisi |
| Deskripsi | Opsional |
| Created Time | Otomatis dibuat saat task disimpan |
| Start Time | Opsional, default mengikuti waktu pembuatan |
| Due Time | Opsional, boleh kosong |
| Priority | Wajib, default High |
| Status | Wajib, default Belum Dimulai |

Setelah task dibuat, aplikasi otomatis kembali ke halaman utama dan daftar task langsung ter-update.

---

### 5.3 Task Detail / Edit Page

Halaman ini digunakan untuk melihat detail task sekaligus mengedit task. View dan edit digabung menjadi satu halaman agar halaman utama tetap bersih dan tidak penuh dengan tombol.

Fitur pada halaman Task Detail:

- Melihat data task.
- Mengubah judul.
- Mengubah deskripsi.
- Mengubah start time.
- Mengubah due time.
- Mengubah priority.
- Mengubah status.
- Menyimpan perubahan dengan konfirmasi.
- Menghapus task dengan konfirmasi.

Konfirmasi edit:

```text
Anda yakin ingin memperbarui task ini?
```

Konfirmasi delete:

```text
Anda yakin ingin menghapus task ini?
```

Setelah update atau delete berhasil, aplikasi otomatis kembali ke halaman utama.

---

### 5.4 Filter & Sort

Fitur Filter & Sort ditampilkan dalam bentuk bottom sheet agar halaman utama tidak terlalu penuh.

Filter yang tersedia:

| Filter | Pilihan |
|---|---|
| Status | Belum Dimulai, Proses, Selesai, Terlewati |
| Priority | High, Low |

Sorting yang tersedia:

| Sorting | Keterangan |
|---|---|
| Judul | Mengurutkan berdasarkan abjad judul |
| Created Time | Mengurutkan berdasarkan waktu pembuatan task |
| Due Time | Mengurutkan berdasarkan deadline |
| Finished Time | Mengurutkan berdasarkan waktu selesai |

Order yang tersedia:

- Ascending
- Descending

---

## 6. Jenis Status Task

Aplikasi menggunakan beberapa jenis status task.

| Status | Keterangan |
|---|---|
| Belum Dimulai | Status default ketika task baru dibuat |
| Proses | Task sedang dikerjakan |
| Selesai | Task sudah selesai dan memiliki finished time |
| Terlewati | Task otomatis dianggap terlewati jika waktu sekarang sudah melewati due time dan task belum selesai |

### Catatan Status Terlewati

Status **Terlewati** tidak disimpan permanen sebagai status utama di database. Status ini dihitung secara otomatis melalui `TaskStatusResolver`.

Logikanya:

```text
Jika dueTime tidak null
dan waktu sekarang > dueTime
dan status bukan Selesai,
maka status tampil sebagai Terlewati.
```

Pendekatan ini membuat data lebih aman, karena jika due time diubah ke waktu yang lebih jauh, task tidak lagi dianggap terlewati.

---

## 7. Jenis Priority

| Priority | Keterangan |
|---|---|
| High | Task prioritas tinggi |
| Low | Task prioritas rendah |

Priority ditampilkan dalam bentuk chip berwarna agar mudah dibedakan secara visual.

---

## 8. Alur Penggunaan Aplikasi

### 8.1 Membuat Task Baru

1. Buka aplikasi Daily Task Manager.
2. Tekan tombol `+ New Task`.
3. Isi judul task.
4. Isi deskripsi jika diperlukan.
5. Pilih start time jika ingin mengubah waktu mulai.
6. Pilih due time jika task memiliki deadline.
7. Pilih priority.
8. Pilih status.
9. Tekan tombol `Create New Task`.
10. Aplikasi kembali ke halaman utama dan task baru muncul di daftar.

---

### 8.2 Menandai Task Selesai

1. Buka halaman utama.
2. Cari task yang ingin diselesaikan.
3. Tekan checkbox pada task card.
4. Status task berubah menjadi `Selesai`.
5. Field `finishedAt` otomatis terisi dengan waktu saat checkbox dicentang.

---

### 8.3 Mengedit Task

1. Buka halaman utama.
2. Tekan salah satu task card.
3. Aplikasi masuk ke halaman Task Detail.
4. Ubah data yang diperlukan.
5. Tekan `Confirm Edit`.
6. Pilih `Ya` pada dialog konfirmasi.
7. Aplikasi kembali ke halaman utama dengan data terbaru.

---

### 8.4 Menghapus Task

1. Buka halaman utama.
2. Tekan task yang ingin dihapus.
3. Tekan tombol `Delete Task`.
4. Pilih `Ya` pada dialog konfirmasi.
5. Task terhapus dari database.
6. Aplikasi kembali ke halaman utama.

---

### 8.5 Menggunakan Filter dan Sorting

1. Tekan tombol `Filter & Sort`.
2. Pilih status yang ingin ditampilkan.
3. Pilih priority yang ingin ditampilkan.
4. Pilih jenis sorting.
5. Pilih ascending atau descending.
6. Tekan `Apply`.
7. Daftar task akan menyesuaikan filter dan sorting.

---

## 9. Struktur Project

Struktur project utama:

```text
app/
└── src/main/java/com/example/dailytaskmanager/
    ├── MainActivity.kt
    ├── data/
    │   ├── local/
    │   │   ├── TaskEntity.kt
    │   │   ├── TaskDao.kt
    │   │   └── TaskDatabase.kt
    │   └── repository/
    │       └── TaskRepository.kt
    ├── domain/
    │   ├── model/
    │   │   ├── Task.kt
    │   │   ├── TaskStatus.kt
    │   │   └── TaskPriority.kt
    │   └── util/
    │       └── TaskStatusResolver.kt
    ├── presentation/
    │   ├── navigation/
    │   │   └── AppNavigation.kt
    │   ├── task_list/
    │   │   ├── TaskListScreen.kt
    │   │   ├── TaskListViewModel.kt
    │   │   └── TaskCard.kt
    │   ├── task_form/
    │   │   ├── TaskFormScreen.kt
    │   │   └── TaskFormViewModel.kt
    │   └── components/
    │       ├── DateTimePickerField.kt
    │       ├── FilterSortSheet.kt
    │       └── ConfirmDialog.kt
    └── ui/theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

---

## 10. Penjelasan File Penting

### 10.1 `MainActivity.kt`

File utama aplikasi Android. File ini menjalankan Compose UI melalui `setContent` dan memanggil `AppNavigation`.

Fungsi utama:

- Menjadi entry point aplikasi.
- Mengaktifkan tema aplikasi.
- Menjalankan sistem navigasi Compose.

---

### 10.2 `TaskEntity.kt`

Representasi tabel `tasks` di Room Database.

Field utama:

| Field | Keterangan |
|---|---|
| id | Primary key task |
| title | Judul task |
| description | Deskripsi task |
| createdAt | Waktu pembuatan task |
| startAt | Waktu mulai task |
| dueAt | Deadline task |
| finishedAt | Waktu task selesai |
| priority | Priority task |
| status | Status task |

---

### 10.3 `TaskDao.kt`

DAO berisi query database untuk task.

Fungsi utama:

- Mengambil seluruh task.
- Mengambil task berdasarkan id.
- Menambahkan task.
- Mengubah task.
- Menghapus task.
- Mengubah status task saat checkbox digunakan.

---

### 10.4 `TaskDatabase.kt`

Konfigurasi Room Database.

Fungsi utama:

- Membuat instance database lokal.
- Menyediakan akses ke `TaskDao`.
- Menjaga database sebagai singleton agar tidak dibuat berulang kali.

---

### 10.5 `TaskRepository.kt`

Lapisan penghubung antara database dan ViewModel.

Fungsi utama:

- Mengubah `TaskEntity` menjadi model domain `Task`.
- Mengubah model domain `Task` menjadi `TaskEntity`.
- Menyediakan fungsi insert, update, delete, dan observe task.
- Menangani update status selesai dari checkbox.

---

### 10.6 `Task.kt`

Model domain utama aplikasi.

Model ini digunakan oleh UI dan ViewModel agar tidak langsung bergantung pada struktur database.

---

### 10.7 `TaskStatus.kt`

Enum status task.

Status yang tersedia:

```text
NOT_STARTED
IN_PROGRESS
DONE
OVERDUE
```

Status `OVERDUE` digunakan untuk tampilan hasil perhitungan otomatis.

---

### 10.8 `TaskPriority.kt`

Enum priority task.

Priority yang tersedia:

```text
HIGH
LOW
```

---

### 10.9 `TaskStatusResolver.kt`

Utility untuk menentukan status tampilan task.

Fungsi ini penting karena status `Terlewati` dihitung berdasarkan waktu sekarang dan due time.

---

### 10.10 `AppNavigation.kt`

Mengatur navigasi antar screen.

Route utama:

| Route | Fungsi |
|---|---|
| `task_list` | Halaman utama |
| `task_create` | Halaman membuat task |
| `task_detail/{taskId}` | Halaman detail dan edit task |

---

### 10.11 `TaskListScreen.kt`

Screen utama aplikasi.

Fungsi utama:

- Menampilkan header aplikasi.
- Menampilkan search bar.
- Menampilkan tombol Filter & Sort.
- Menampilkan tombol Reset.
- Menampilkan list task.
- Menampilkan Floating Action Button untuk membuat task baru.

---

### 10.12 `TaskListViewModel.kt`

ViewModel untuk halaman utama.

Fungsi utama:

- Menyimpan state search.
- Menyimpan state filter status.
- Menyimpan state filter priority.
- Menyimpan state sorting.
- Menggabungkan data dari database dengan filter dan sorting.
- Menyediakan fungsi checkbox selesai.
- Memperbarui waktu sekarang secara berkala agar status Terlewati dapat berubah otomatis.

---

### 10.13 `TaskCard.kt`

Komponen tampilan untuk satu task.

Fitur tampilan:

- Warna card sesuai status.
- Checkbox selesai.
- Judul task.
- Deskripsi task.
- Created time.
- Due time.
- Finished time jika ada.
- Chip priority.
- Chip status.
- Efek pressed ketika card ditekan.

---

### 10.14 `TaskFormScreen.kt`

Screen untuk membuat dan mengedit task.

Fungsi utama:

- Menampilkan form input task.
- Menampilkan field date time.
- Menampilkan dropdown priority.
- Menampilkan dropdown status.
- Menampilkan tombol create.
- Menampilkan tombol confirm edit.
- Menampilkan tombol delete task.
- Menampilkan dialog konfirmasi update dan delete.

---

### 10.15 `TaskFormViewModel.kt`

ViewModel untuk form create dan edit task.

Fungsi utama:

- Menyimpan state form.
- Meload data task jika mode edit.
- Validasi judul task.
- Membuat task baru.
- Mengupdate task.
- Menghapus task.
- Mengatur finished time jika status menjadi selesai.

---

### 10.16 `DateTimePickerField.kt`

Komponen reusable untuk memilih tanggal dan waktu.

Fungsi utama:

- Menampilkan field tanggal dan waktu.
- Membuka DatePicker.
- Membuka TimePicker setelah tanggal dipilih.
- Mendukung clear value untuk due time.

---

### 10.17 `FilterSortSheet.kt`

Bottom sheet untuk filter dan sorting.

Fungsi utama:

- Filter status.
- Filter priority.
- Sorting berdasarkan field tertentu.
- Pilihan ascending atau descending.
- Tombol reset.
- Tombol apply.
- Mendukung scroll agar tetap aman di layar kecil.

---

### 10.18 `ConfirmDialog.kt`

Komponen dialog konfirmasi.

Digunakan untuk:

- Konfirmasi update task.
- Konfirmasi delete task.

Untuk delete, dialog menggunakan mode destructive sehingga tombol konfirmasi memakai warna error.

---

### 10.19 `Color.kt`, `Theme.kt`, dan `Type.kt`

File tema aplikasi.

Fungsi utama:

- Menentukan warna utama aplikasi.
- Menentukan warna background.
- Menentukan warna surface.
- Menentukan warna status task.
- Menentukan warna priority.
- Mengatur Material Theme.

---

## 11. Desain UI

Desain UI dibuat sederhana tetapi tetap menarik secara visual.

Prinsip desain:

- Tidak terlalu banyak teks.
- Warna status membantu pengguna membaca kondisi task.
- Komponen menggunakan rounded corner.
- Card memiliki elevation agar tidak terlalu flat.
- Background tidak putih polos.
- Filter diletakkan di bottom sheet agar halaman utama tetap bersih.
- Task Detail dan Edit digabung agar alur pengguna lebih sederhana.

### Warna Status

| Status | Warna Visual |
|---|---|
| Belum Dimulai | Biru lembut |
| Proses | Oranye lembut |
| Selesai | Hijau lembut |
| Terlewati | Merah lembut |

### Warna Priority

| Priority | Warna Visual |
|---|---|
| High | Merah muda |
| Low | Hijau |

---

## 12. Screenshot Aplikasi

| Halaman | Screenshot | Keterangan |
|---|---|---|
| Create Task | <img src="./screenshot/create_task.jpg" alt="Create Task" width="220"/> | Halaman untuk membuat task baru. User dapat mengisi judul, deskripsi, start time, due time, priority, dan status. |
| List Task | <img src="./screenshot/list_task.jpg" alt="List Task" width="220"/> | Halaman utama aplikasi. Menampilkan daftar task, search bar, tombol filter, tombol reset, dan tombol tambah task. |
| Task Detail | <img src="./screenshot/task_detail.jpg" alt="Task Detail" width="220"/> | Halaman detail task yang juga digunakan untuk mengedit dan menghapus task. |
| Filter & Sort | <img src="./screenshot/filter.jpg" alt="Filter and Sort" width="220"/> | Bottom sheet untuk mengatur filter status, filter priority, sorting, dan urutan data. |

---

## 13. Konfigurasi Gradle

Project menggunakan Version Catalog pada file:

```text
gradle/libs.versions.toml
```

Dependency utama:

| Dependency | Fungsi |
|---|---|
| Jetpack Compose | Membangun UI deklaratif |
| Material 3 | Komponen UI modern |
| Navigation Compose | Navigasi antar halaman |
| Lifecycle Compose | Menghubungkan StateFlow dengan Compose |
| Room Runtime | Database lokal |
| Room KTX | Integrasi Room dengan Coroutine dan Flow |
| Room Compiler | Generate kode Room melalui KSP |
| KSP | Kotlin Symbol Processing untuk Room |

Plugin utama:

| Plugin | Fungsi |
|---|---|
| Android Application | Plugin utama aplikasi Android |
| Kotlin Compose | Compose compiler plugin |
| KSP | Compiler processor untuk Room |

Catatan konfigurasi:

Pada project ini digunakan AGP 9 dan built-in Kotlin. Karena Room memakai KSP dan KSP menghasilkan source tambahan, file `gradle.properties` perlu memiliki konfigurasi:

```properties
android.disallowKotlinSourceSets=false
```

Konfigurasi ini digunakan agar generated source dari KSP dapat diterima saat proses build.

---

## 14. Cara Membuka Project di Android Studio

### 14.1 Dari GitHub

1. Buka Android Studio.
2. Pilih `File > New > Project from Version Control`.
3. Masukkan URL repository GitHub.
4. Klik `Clone`.
5. Tunggu Gradle Sync selesai.
6. Jalankan aplikasi dengan tombol `Run`.

### 14.2 Dari File ZIP

1. Extract file ZIP project.
2. Buka Android Studio.
3. Pilih `File > Open`.
4. Pilih folder project `DailyTaskManager`.
5. Tunggu Gradle Sync.
6. Jalankan aplikasi.

---

## 15. Cara Share Project ke Teman

Cara yang direkomendasikan adalah menggunakan GitHub.

File yang harus ikut:

```text
app/
gradle/
build.gradle.kts
settings.gradle.kts
gradle.properties
gradlew
gradlew.bat
.gitignore
```

File yang tidak perlu dikirim:

```text
.gradle/
.idea/
app/build/
build/
local.properties
```

Jika menggunakan ZIP, hapus folder cache dan build terlebih dahulu agar ukuran project lebih kecil.

---

## 16. Cara Build dan Menjalankan Project

### 16.1 Sync Project

Di Android Studio:

```text
File > Sync Project with Gradle Files
```

### 16.2 Clean Project

```text
Build > Clean Project
```

### 16.3 Rebuild Project

```text
Build > Rebuild Project
```

Jika berhasil, akan muncul pesan:

```text
BUILD SUCCESSFUL
```

### 16.4 Run di Emulator atau Real Device

1. Pilih device di toolbar Android Studio.
2. Klik tombol `Run`.
3. Aplikasi akan dibuild, diinstall, dan dijalankan.

---

## 17. Cara Build APK

### 17.1 Build APK dari Android Studio

1. Buka Android Studio.
2. Pilih menu:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

3. Tunggu proses build selesai.
4. Klik `Locate`.
5. File APK berada di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

APK debug ini dapat digunakan untuk testing dan demo di real device.

---

### 17.2 Build APK dari Terminal

Buka terminal di root project, lalu jalankan:

```bash
.\gradlew.bat clean
```

Lalu:

```bash
.\gradlew.bat :app:assembleDebug
```

Hasil APK berada di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 18. Cara Install APK di HP Android

1. Kirim file `app-debug.apk` ke HP.
2. Buka file APK.
3. Jika muncul peringatan install unknown apps, aktifkan izin install dari aplikasi yang digunakan.
4. Tekan `Install`.
5. Setelah berhasil, buka aplikasi Daily Task Manager.

---

## 19. Pengujian Fitur

Daftar pengujian manual:

| No | Pengujian | Hasil yang Diharapkan |
|---|---|---|
| 1 | Membuka aplikasi | Aplikasi terbuka tanpa crash |
| 2 | Membuat task baru | Task tersimpan dan muncul di list |
| 3 | Menutup dan membuka aplikasi | Task tetap tersimpan |
| 4 | Mencentang checkbox | Status berubah menjadi Selesai |
| 5 | Membatalkan checkbox | Status kembali menjadi Proses |
| 6 | Mengedit task | Data task berhasil diperbarui |
| 7 | Menghapus task | Task hilang dari daftar |
| 8 | Search task | Task terfilter berdasarkan judul atau deskripsi |
| 9 | Filter status | Hanya status terpilih yang tampil |
| 10 | Filter priority | Hanya priority terpilih yang tampil |
| 11 | Sorting due time | Task terurut berdasarkan deadline |
| 12 | Due time lewat | Status tampil sebagai Terlewati |
| 13 | Reset filter | Filter kembali ke default |

---

## 20. Permasalahan yang Pernah Ditemui

Selama proses pengembangan, terdapat beberapa masalah yang diselesaikan.

### 20.1 Konflik Plugin Kotlin Android

Pada AGP 9 dengan built-in Kotlin, plugin `org.jetbrains.kotlin.android` tidak perlu diterapkan manual. Jika dipasang manual, Gradle dapat memunculkan konflik plugin.

Solusi:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}
```

### 20.2 Error KSP Generated Source

Error:

```text
Using kotlin.sourceSets DSL to add Kotlin sources is not allowed with built-in Kotlin.
```

Solusi pada `gradle.properties`:

```properties
android.disallowKotlinSourceSets=false
```

### 20.3 Bottom Sheet Filter Terpotong

Filter & Sort sempat terpotong pada layar kecil karena konten bottom sheet terlalu panjang.

Solusi:

- Menggunakan `verticalScroll`.
- Menggunakan `rememberModalBottomSheetState(skipPartiallyExpanded = true)`.

### 20.4 ExtendedFloatingActionButton Error

Parameter `text = {}` pada `ExtendedFloatingActionButton` tidak cocok dengan versi Material3 yang digunakan.

Solusi:

```kotlin
ExtendedFloatingActionButton(
    onClick = onCreateTask
) {
    Text("+ New Task")
}
```

---

## 21. Kesimpulan

Daily Task Manager berhasil dibuat sebagai aplikasi task manager berbasis Android yang dapat berjalan di emulator maupun real device. Aplikasi ini memiliki fitur utama seperti create task, edit task, delete task, checkbox selesai, filter, sorting, status otomatis terlewati, dan penyimpanan data lokal menggunakan Room Database.

Secara teknis, project ini menggunakan Kotlin, Jetpack Compose, Material Design 3, Room Database, Navigation Compose, ViewModel, StateFlow, Coroutine, dan Repository Pattern. Dengan struktur project yang rapi, aplikasi ini mudah dikembangkan kembali untuk fitur tambahan seperti reminder notification, calendar view, dark mode, atau sinkronisasi cloud.

---

## 22. Rencana Pengembangan Lanjutan

Beberapa fitur yang dapat ditambahkan di masa depan:

- Reminder notification sebelum due time.
- Calendar view untuk melihat task berdasarkan tanggal.
- Dark mode.
- Statistik jumlah task selesai dan belum selesai.
- Arsip task selesai.
- Export data task.
- Sinkronisasi cloud.
- Login user.
- Backup dan restore database.

---

<p align="center">
  <b>Daily Task Manager</b><br>
  Built with Kotlin, Jetpack Compose, Material Design 3, and Room Database.
</p>
