# BasicMVVM — Tugas 1: Delete User dengan Konfirmasi Dialog

## 📋 Deskripsi
Project Android menggunakan arsitektur **MVVM** (Model-View-ViewModel) dengan fitur:
- Menampilkan daftar user dalam RecyclerView
- **[TUGAS 1]** Hapus user dengan konfirmasi AlertDialog

## 🏗️ Arsitektur MVVM

```
app/src/main/java/com/example/basicmvvm/
├── data/
│   ├── model/
│   │   └── User.kt               ← Data class (Model)
│   └── repository/
│       └── UserRepository.kt     ← Data access layer
├── viewmodel/
│   └── UserViewModel.kt          ← Business logic + UI state
└── view/
    ├── MainActivity.kt           ← UI (Activity)
    └── UserAdapter.kt            ← RecyclerView Adapter
```

## ⚙️ Setup di Android Studio

### Requirements
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Android SDK API 34
- Minimum device/emulator API 24 (Android 7.0)

### Langkah Import Project
1. Buka **Android Studio**
2. Pilih **File → Open**
3. Navigasi ke folder **BasicMVVM** ini
4. Klik **OK** dan tunggu Gradle sync selesai
5. Klik **Run ▶** untuk menjalankan di emulator atau device

### Jika Gradle Sync gagal
- Pastikan koneksi internet aktif (Gradle perlu download dependencies)
- Pastikan JDK sudah di-set: **File → Project Structure → SDK Location**

## ✅ Fitur Tugas 1

| Fitur | Status |
|-------|--------|
| Tampilkan daftar user dengan RecyclerView | ✅ |
| Tombol delete (ikon merah) di setiap item | ✅ |
| AlertDialog konfirmasi sebelum hapus | ✅ |
| List update otomatis setelah hapus | ✅ |
| Snackbar feedback setelah berhasil | ✅ |
| Alur MVVM terjaga (View → ViewModel → Repository) | ✅ |

## 🔄 Alur Data (Unidirectional Data Flow)

```
User klik btnDelete
        ↓
UserAdapter → showDeleteConfirmationDialog()
        ↓
User klik "Ya, Hapus"
        ↓
onDeleteClick callback → MainActivity
        ↓
viewModel.deleteUser(userId)
        ↓
viewModelScope.launch { repository.deleteUser() }
        ↓
_users.value diupdate (filter lokal)
_deleteSuccess.value = true
        ↓
Observer di MainActivity reaktif
        ↓
RecyclerView terupdate + Snackbar muncul ✓
```

## 📦 Dependencies
- Kotlin Coroutines 1.8.1
- LiveData + ViewModel 2.8.3
- RecyclerView 1.3.2
- Material Components 1.12.0
- Activity KTX 1.9.0
