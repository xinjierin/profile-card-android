package com.example.kartuprofilpink

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Pertemuan 10–11 — satu objek Retrofit untuk seluruh aplikasi.
// BASE_URL harus diakhiri garis miring ("/"), sesuai aturan Retrofit.
object RetrofitClient {
    const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
