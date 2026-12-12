# Profile Card

Profile Card adalah aplikasi Android untuk membuat kartu profil sederhana. Isi nama, email, dan tahun lahir, lalu aplikasi menampilkan inisial, umur, dan kategori umur. Tampilannya berbahasa Indonesia dengan tema dusty pink.

## Fitur

| Menu | Yang bisa dicoba |
|---|---|
| **Profil Saya** | Validasi isian, simpan satu profil di perangkat, dan buka lagi tanpa mengisi ulang. Tombol **Batal** hanya mengosongkan formulir. |
| **Kartu profil** | Lihat detail profil atau tekan **Hapus profil tersimpan** dan konfirmasi untuk menghapus data. |
| **Lihat daftar pengguna** | Ambil daftar pengguna contoh dari JSONPlaceholder. |
| **Rekomendasi lagu** | Jelajahi rak **Indie Indonesia** dan **Hip-hop & R&B**. Tiap rak menampilkan hingga 15 lagu dari iTunes Search API. Gunakan **Acak lagu** untuk mencoba pilihan lain, atau ketuk judul untuk mencari lagu dan artisnya di YouTube. |
| **Fitur perangkat** | Coba notifikasi lokal, ambil foto lewat aplikasi kamera, dan lihat lokasi terakhir yang tersedia. |

Nama, email, dan tahun lahir disimpan di perangkat dan tidak dikirim ke API. Daftar pengguna dan rekomendasi lagu butuh internet. Jika koneksi gagal, aktifkan kembali internet lalu tekan **Coba lagi**.

## Menjalankan di Windows

### Persiapan

- **Android Studio** untuk memasang SDK dan menjalankan emulator.
- **JDK 17**, **Android SDK Platform 34**, dan **Android SDK Build-Tools 34.0.0**. Pasang SDK dan build tools lewat **SDK Manager** di Android Studio.
- Emulator atau HP dengan **Android 7.0 (API 24) atau lebih baru**. Pilih Android 13 ke atas kalau ingin mencoba dialog izin notifikasi.
- Koneksi internet untuk sinkronisasi Gradle dan mengunduh dependensi saat build pertama.

### Opsi 1: Android Studio

1. Ekstrak proyek jika masih dalam ZIP. Di Android Studio, pilih **Open** dan buka folder yang berisi `settings.gradle` serta `gradlew.bat`.
2. Tunggu **Gradle Sync** selesai. Kalau versi Java bermasalah, pilih JDK 17 di **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
3. Buka **Device Manager** dan jalankan emulator, atau sambungkan HP dengan **USB debugging** aktif. Pilih perangkatnya lalu klik **Run**. Aplikasi muncul sebagai **Profile Card**.

### Opsi 2: Build APK lewat terminal Windows

Buka Command Prompt (CMD) atau PowerShell di folder yang berisi `gradlew.bat`. Pastikan `JAVA_HOME` mengarah ke JDK 17, atau `java` versi 17 tersedia di `PATH`. Perintahnya sama di kedua terminal:

```bat
.\gradlew.bat :app:assembleDebug --console=plain --info
```

Setelah `BUILD SUCCESSFUL`, APK ada di `app\build\outputs\apk\debug\app-debug.apk`. Pilih APK itu lewat menu **Install APK** di emulator, atau seret ke jendela emulator Android Studio. Untuk perangkat yang sudah terhubung lewat ADB, alternatifnya:

```bat
.\gradlew.bat :app:installDebug
```

Kalau muncul `SDK location not found`, ambil **Android SDK Location** dari SDK Manager. Tambahkan atau sesuaikan `sdk.dir` di `local.properties` pada folder proyek. Contoh, pakai slash `/` dan ganti `Nama` sesuai lokasi di komputermu:

```properties
sdk.dir=C:/Users/Nama/AppData/Local/Android/Sdk
```

Di macOS atau Linux, tugas Gradle-nya sama; ganti `.\gradlew.bat` dengan `./gradlew` dan pakai lokasi JDK serta SDK di komputermu.

## Cek setelah aplikasi berjalan

1. **Profil:** isi data contoh dan tekan **Simpan**. Buka ulang aplikasi untuk memastikan data masih ada. Tekan **Batal** di form, lalu buka **Lihat profil tersimpan** untuk memastikan kartu lama tetap ada. Coba batalkan dialog hapus, lalu ulangi dan konfirmasi; form harus kosong saat kembali.
2. **Daftar pengguna dan lagu:** buka kedua menu dengan internet mati. Setelah request gagal, pastikan pesan koneksi dan tombol **Coba lagi** muncul. Nyalakan internet, coba lagi, pindah rak lagu, lalu cek **Acak lagu** dan pencarian YouTube.
3. **Perangkat:** cek notifikasi di panel Android, ambil foto, dan coba izin lokasi. Kalau emulator belum punya lokasi terakhir, set lokasi virtual dan buka aplikasi Peta dulu sebelum mencoba lagi.

Tes unit untuk pencampuran dan pengacakan lagu bisa dijalankan dengan `.\gradlew.bat :app:testDebugUnitTest` di CMD atau PowerShell.

**Teknis:** Kotlin, layout XML, Material Components, Retrofit/Gson, dan SharedPreferences. `minSdk` 24, `compileSdk`/`targetSdk` 34, Gradle Wrapper 8.7. Package ID: `com.example.kartuprofilpink`.
