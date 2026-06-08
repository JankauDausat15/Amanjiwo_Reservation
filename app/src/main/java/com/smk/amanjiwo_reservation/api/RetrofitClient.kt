package com.smk.amanjiwo_reservation.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {


    private const val BASE_URL = "http://172.27.249.78:8001/api/"

    val instance: ApiService by lazy {

        // 1. Logging Interceptor: Untuk melihat detail Request & Response di Logcat
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // 2. OkHttpClient: Mengatur durasi tunggu (Timeout) dan Interceptor
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(60, TimeUnit.SECONDS) // Saya naikkan ke 60s biar lebih aman
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            // Tambahkan ini jika nanti butuh handling cookies/session
            .retryOnConnectionFailure(true)
            .build()

        // 3. Retrofit Builder: Menyatukan Base URL, Client, dan Converter GSON
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        retrofit.create(ApiService::class.java)
    }
}