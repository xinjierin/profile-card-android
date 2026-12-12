package com.example.kartuprofilpink

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class UserListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        val rvUsers = findViewById<RecyclerView>(R.id.rvUsers)
        val progress = findViewById<ProgressBar>(R.id.progressBar)
        val status = findViewById<TextView>(R.id.tvStatusUser)
        val retry = findViewById<Button>(R.id.btnUlangPengguna)
        rvUsers.layoutManager = LinearLayoutManager(this)

        fun muatPengguna() {
            retry.isVisible = false
            progress.isVisible = true
            status.setText(R.string.memuat_data)
            lifecycleScope.launch {
                try {
                    val users = RetrofitClient.api.getUsers()
                    rvUsers.adapter = UserAdapter(users)
                    status.text = if (users.isEmpty()) getString(R.string.pengguna_kosong)
                    else getString(R.string.pengguna_dimuat, users.size)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: IOException) {
                    status.setText(R.string.gagal_terhubung)
                    retry.isVisible = true
                } catch (_: Exception) {
                    status.setText(R.string.pengguna_gagal)
                    retry.isVisible = true
                } finally {
                    progress.isVisible = false
                }
            }
        }

        retry.setOnClickListener { muatPengguna() }
        muatPengguna()
    }
}
