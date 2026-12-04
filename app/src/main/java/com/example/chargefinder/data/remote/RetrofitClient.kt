
package com.example.chargefinder.data.remote

import android.util.Log
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL =
        "https://overpass-api.de/"

    private val okHttpClient = OkHttpClient.Builder()

        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)

        .addInterceptor { chain ->

            val request = chain.request()
                .newBuilder()
                .header(
                    "User-Agent",
                    "ChargeFinder/1.0 (University Android Project)"
                )
                .header("Accept", "application/json")
                .build()

            val response = chain.proceed(request)

            Log.d(
                "ChargeFinderAPI",
                "HTTP Status: ${response.code}"
            )

            Log.d(
                "ChargeFinderAPI",
                "Content-Type: ${response.header("Content-Type")}"
            )

            if (!response.isSuccessful) {

                Log.e(
                    "ChargeFinderAPI",
                    response.peekBody(4096L).string()
                )
            }

            response
        }

        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    val overpassApi: OverpassApi by lazy {
        retrofit.create(OverpassApi::class.java)
    }
}
