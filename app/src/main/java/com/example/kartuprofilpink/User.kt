package com.example.kartuprofilpink

// Pertemuan 10 — model data untuk satu pengguna dari REST API.
// Field-nya mengikuti JSON https://jsonplaceholder.typicode.com/users.
data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String
)
