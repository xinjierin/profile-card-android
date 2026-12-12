package com.example.kartuprofilpink

import retrofit2.http.GET

// Pertemuan 11 — definisi endpoint REST API.
// GET /users mengembalikan daftar semua pengguna (10 pengguna).
// suspend: Retrofit mengeksekusi panggilan ini secara coroutine —
// dijeda saat menunggu jawaban server, dilanjutkan saat data datang.
// Tanpa Call, tanpa enqueue (itu cara callback Pertemuan 10).
interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>
}
