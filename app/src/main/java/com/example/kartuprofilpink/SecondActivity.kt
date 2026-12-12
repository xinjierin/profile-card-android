package com.example.kartuprofilpink

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class SecondActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val tvInisial = findViewById<TextView>(R.id.tvInisial)
        val tvNamaDiterima = findViewById<TextView>(R.id.tvNamaDiterima)
        val tvEmailDiterima = findViewById<TextView>(R.id.tvEmailDiterima)
        val tvUmurDiterima = findViewById<TextView>(R.id.tvUmurDiterima)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        val profil = getSharedPreferences(PROFILE_PREFS, MODE_PRIVATE)
        val nama = profil.getString(PROFILE_NAME, null)
        val email = profil.getString(PROFILE_EMAIL, null)
        val tahunLahir = profil.getString(PROFILE_BIRTH_YEAR, null)?.toIntOrNull()
        val umur = tahunLahir?.let { Calendar.getInstance().get(Calendar.YEAR) - it } ?: -1
        val kategori = when (umur) {
            in 0..12 -> "Anak"
            in 13..17 -> "Remaja"
            in 18..59 -> "Dewasa"
            in 60..Int.MAX_VALUE -> "Lansia"
            else -> getString(R.string.data_profil_tidak_tersedia)
        }

        tvNamaDiterima.text = nama ?: getString(R.string.data_profil_tidak_tersedia)
        tvEmailDiterima.text = email ?: getString(R.string.data_profil_tidak_tersedia)
        tvUmurDiterima.text = if (umur >= 0) {
            getString(R.string.umur_dalam_tahun, umur)
        } else {
            getString(R.string.data_profil_tidak_tersedia)
        }
        findViewById<TextView>(R.id.tvKategoriDiterima).text = kategori

        // Ambil maksimal dua inisial dari nama tersimpan.
        tvInisial.text = nama
            ?.split(" ")
            ?.filter { it.isNotEmpty() }
            ?.take(2)
            ?.joinToString("") { it.first().uppercase() }
            ?: "?"

        btnKembali.setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnHapusProfil).apply {
            isVisible = nama != null
            setOnClickListener {
                MaterialAlertDialogBuilder(this@SecondActivity)
                    .setTitle(R.string.konfirmasi_hapus_profil)
                    .setMessage(R.string.pesan_hapus_profil)
                    .setNegativeButton(R.string.tombol_batal, null)
                    .setPositiveButton(R.string.tombol_hapus) { _, _ ->
                        profil.edit().clear().apply()
                        setResult(RESULT_OK)
                        finish()
                    }
                    .show()
            }
        }
    }
}
