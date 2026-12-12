package com.example.kartuprofilpink

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// BARU di Pertemuan 12 — notifikasi lokal + kamera bawaan + lokasi terakhir.
class DeviceActivity : AppCompatActivity() {

    companion object {
        private const val CHANNEL_ID = "kartu_profil_info"
        private const val NOTIF_ID = 1201
    }

    private lateinit var panelHasil: android.view.View
    private lateinit var tvJudulHasil: TextView
    private lateinit var tvStatusPerangkat: TextView
    private lateinit var ivFotoKamera: ImageView

    private fun tampilkanHasil(@StringRes judul: Int, detail: String? = null, foto: Bitmap? = null) {
        tvJudulHasil.setText(judul)
        tvStatusPerangkat.text = detail
        tvStatusPerangkat.isVisible = !detail.isNullOrEmpty()
        ivFotoKamera.setImageBitmap(foto)
        ivFotoKamera.isVisible = foto != null
        panelHasil.isVisible = true
    }

    private val mintaIzinNotifikasi = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (diizinkan) {
            tampilkanNotifikasi()
        } else {
            tampilkanHasil(R.string.judul_notifikasi_belum_izin, getString(R.string.notifikasi_belum_izin))
        }
    }

    private val mintaIzinLokasi = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { izin ->
        val fine = izin[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = izin[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fine || coarse) {
            tampilkanLokasiTerakhir()
        } else {
            tampilkanHasil(R.string.judul_lokasi_belum_izin, getString(R.string.lokasi_belum_izin))
        }
    }

    private val ambilFoto = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            tampilkanHasil(R.string.foto_berhasil, foto = bitmap)
        } else {
            tampilkanHasil(R.string.foto_dibatalkan)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device)

        panelHasil = findViewById(R.id.panelHasilPerangkat)
        tvJudulHasil = findViewById(R.id.tvJudulHasilPerangkat)
        tvStatusPerangkat = findViewById(R.id.tvStatusPerangkat)
        ivFotoKamera = findViewById(R.id.ivFotoKamera)

        buatChannelNotifikasi()

        findViewById<MaterialButton>(R.id.btnNotifikasi).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                mintaIzinNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                tampilkanNotifikasi()
            }
        }

        findViewById<MaterialButton>(R.id.btnKamera).setOnClickListener {
            try {
                ambilFoto.launch(null)
            } catch (e: Exception) {
                tampilkanHasil(R.string.kamera_tidak_tersedia)
            }
        }

        findViewById<MaterialButton>(R.id.btnLokasi).setOnClickListener {
            if (hasLocationPermission()) {
                tampilkanLokasiTerakhir()
            } else {
                mintaIzinLokasi.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        findViewById<MaterialButton>(R.id.btnKembali).setOnClickListener {
            finish()
        }
    }

    private fun buatChannelNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notifikasi_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notifikasi_channel_desc)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun tampilkanNotifikasi() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifikasi = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(getString(R.string.notifikasi_title))
            .setContentText(getString(R.string.notifikasi_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = NotificationManagerCompat.from(this)
        val channel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.getNotificationChannel(CHANNEL_ID)
        } else null
        if (!manager.areNotificationsEnabled() || channel?.importance == NotificationManager.IMPORTANCE_NONE) {
            tampilkanHasil(R.string.judul_notifikasi_belum_izin, getString(R.string.notifikasi_belum_izin))
            return
        }
        manager.notify(NOTIF_ID, notifikasi)
        tampilkanHasil(R.string.judul_notifikasi_terkirim, getString(R.string.notifikasi_terkirim))
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    private fun tampilkanLokasiTerakhir() {
        try {
            val manager = getSystemService(LOCATION_SERVICE) as LocationManager
            val gpsAktif = manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val jaringanAktif = manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

            if (!gpsAktif && !jaringanAktif) {
                tampilkanHasil(R.string.judul_gps_mati, getString(R.string.gps_mati))
                return
            }

            val lokasi: Location? = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            if (lokasi == null) {
                tampilkanHasil(R.string.judul_lokasi_belum_tersedia, getString(R.string.lokasi_belum_tersedia))
            } else {
                val waktu = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(Date(lokasi.time))

                tampilkanHasil(
                    R.string.judul_lokasi_terakhir,
                    getString(R.string.lokasi_terakhir, lokasi.latitude, lokasi.longitude, lokasi.accuracy, waktu)
                )
            }
        } catch (e: SecurityException) {
            tampilkanHasil(R.string.judul_lokasi_belum_izin, getString(R.string.lokasi_belum_izin))
        }
    }
}
