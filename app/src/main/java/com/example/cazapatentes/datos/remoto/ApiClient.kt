package com.example.cazapatentes.datos.remoto

import android.os.Build
import com.example.cazapatentes.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private fun esEmulador(): Boolean {
    val fp = Build.FINGERPRINT.lowercase()
    val model = Build.MODEL.lowercase()
    val brand = Build.BRAND.lowercase()
    val device = Build.DEVICE.lowercase()
    return ("generic" in fp || "google_sdk" in fp || "emulator" in fp ||
            "sdk_gphone" in model || device == "sdk" || brand == "google")
}

object ApiClient {
    private val BASE_URL: String by lazy {
        if (esEmulador()) "http://10.0.2.2/cazapatentes_api/"
        else BuildConfig.API_BASE // http://10.50.92.76/cazapatentes_api/
    }

    private fun client(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }
        return builder.build()
    }

    val api: CazaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CazaApi::class.java)
    }
}
