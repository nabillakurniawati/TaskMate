TASKMATE - ANDROID STUDIO PROJECT
=================================

Aplikasi manajemen tugas mahasiswa untuk proyek UAS.
Bahasa: Kotlin
Tampilan: XML
Database lokal: Room

FITUR
-----
- Dashboard jumlah total tugas dan tugas yang belum selesai
- Tambah tugas
- Melihat daftar tugas
- Edit tugas
- Hapus tugas
- Mengubah status selesai/belum selesai
- Memilih deadline melalui Date Picker
- Data tersimpan secara lokal menggunakan Room Database

CARA MEMBUKA
------------
1. Ekstrak file ZIP ini.
2. Buka Android Studio.
3. Pilih File > Open.
4. Pilih folder TaskMate hasil ekstrak (folder yang berisi settings.gradle.kts).
5. Tunggu Gradle Sync selesai.
6. Jalankan aplikasi menggunakan emulator atau perangkat Android.

CATATAN
-------
- Project ini menggunakan Android Gradle Plugin 8.5.2 dan Kotlin 1.9.24.
- Disarankan menggunakan JDK 17.
- Pastikan koneksi internet tersedia saat Gradle pertama kali mengunduh dependencies.
- Jika Android Studio meminta instalasi Android SDK Platform 35, pilih Install.
- Project ini adalah aplikasi lokal/offline; data disimpan di database perangkat.
