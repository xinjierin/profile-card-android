package com.example.kartuprofilpink

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import java.util.Calendar

internal const val PROFILE_PREFS = "profil"
internal const val PROFILE_NAME = "nama"
internal const val PROFILE_EMAIL = "email"
internal const val PROFILE_BIRTH_YEAR = "tahun_lahir"
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etTahunLahir = findViewById<EditText>(R.id.etTahunLahir)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnBatal = findViewById<Button>(R.id.btnBatal)
        val btnLihatProfil = findViewById<Button>(R.id.btnLihatProfil)
        val btnLihatPengguna = findViewById<Button>(R.id.btnLihatPengguna)
        val btnFiturPerangkat = findViewById<Button>(R.id.btnFiturPerangkat)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val profil = getSharedPreferences(PROFILE_PREFS, MODE_PRIVATE)
        btnLihatProfil.isVisible = profil.contains(PROFILE_NAME)
        if (savedInstanceState == null) {
            etNama.setText(profil.getString(PROFILE_NAME, ""))
            etEmail.setText(profil.getString(PROFILE_EMAIL, ""))
            etTahunLahir.setText(profil.getString(PROFILE_BIRTH_YEAR, ""))
        }

        fun kosongkanFormulir() {
            for (kolom in listOf(etNama, etEmail, etTahunLahir)) {
                kolom.text.clear()
                kolom.error = null
            }
        }

        val layarProfil = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { hasil ->
            if (hasil.resultCode == RESULT_OK) {
                kosongkanFormulir()
                btnLihatProfil.isVisible = false
                tvStatus.setText(R.string.profil_dihapus)
                Toast.makeText(this, R.string.profil_dihapus, Toast.LENGTH_SHORT).show()
            }
        }

        btnLihatProfil.setOnClickListener {
            layarProfil.launch(Intent(this, SecondActivity::class.java))
        }

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val teksTahun = etTahunLahir.text.toString().trim()

            // --- Latihan 1: validasi berlapis, dari kolom pertama. ---
            // Begitu ada yang tidak lolos, beri tanda error pada kolomnya,
            // pindahkan fokus ke kolom itu, lalu berhenti (return).
            if (nama.isEmpty()) {
                etNama.error = "Nama tidak boleh kosong"
                etNama.requestFocus()
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                etEmail.error = "Email tidak boleh kosong"
                etEmail.requestFocus()
                return@setOnClickListener
            }
            // Pemeriksaan format sederhana: harus ada "@" dan "." sesudahnya.
            if (!email.contains("@") || !email.contains(".")) {
                etEmail.error = "Format email belum benar (contoh: nama@mail.com)"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            // --- Latihan 2: konversi aman + validasi angka. ---
            // toIntOrNull() menghasilkan null bila isinya bukan angka,
            // sehingga aplikasi tidak crash seperti bila memakai toInt().
            val tahunLahir = teksTahun.toIntOrNull()
            if (tahunLahir == null) {
                etTahunLahir.error = "Tahun lahir harus berupa angka, mis. 2004"
                etTahunLahir.requestFocus()
                return@setOnClickListener
            }
            val tahunSekarang = Calendar.getInstance().get(Calendar.YEAR)
            if (tahunLahir < 1950 || tahunLahir > tahunSekarang) {
                etTahunLahir.error = "Tahun lahir harus antara 1950 dan $tahunSekarang"
                etTahunLahir.requestFocus()
                return@setOnClickListener
            }

            profil.edit()
                .putString(PROFILE_NAME, nama)
                .putString(PROFILE_EMAIL, email)
                .putString(PROFILE_BIRTH_YEAR, teksTahun)
                .apply()
            btnLihatProfil.isVisible = true
            tvStatus.text = getString(R.string.profil_disimpan, nama)
            Toast.makeText(this, "Kartu profil siap", Toast.LENGTH_SHORT).show()
            layarProfil.launch(Intent(this, SecondActivity::class.java))
        }

        // Batal hanya mengosongkan formulir, bukan profil tersimpan.
        btnBatal.setOnClickListener {
            kosongkanFormulir()
            tvStatus.text = ""
            etNama.requestFocus()
            Toast.makeText(this, "Formulir dibersihkan", Toast.LENGTH_SHORT).show()
        }

        // BARU di Pertemuan 10: buka daftar pengguna dari REST API.
        btnLihatPengguna.setOnClickListener {
            val intent = Intent(this, UserListActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnRekomendasiLagu).setOnClickListener {
            startActivity(Intent(this, SongShelfActivity::class.java))
        }

        // BARU di Pertemuan 12: buka permission + notifikasi lokal.
        btnFiturPerangkat.setOnClickListener {
            startActivity(Intent(this, DeviceActivity::class.java))
        }

        // Tekan lama tombol Simpan -> tampilkan petunjuk (dari Pertemuan 6).
        btnSimpan.setOnLongClickListener {
            tvStatus.text = "Tekan biasa tombol Simpan untuk menyimpan & pindah layar"
            true
        }
    }
}
