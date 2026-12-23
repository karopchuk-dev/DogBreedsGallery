package com.masters.dogbreedsgallery.data.remote

import com.masters.dogbreedsgallery.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://api.thedogapi.com/v1/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->

            val request = chain.request()
                .newBuilder()
                .apply {
                    if (BuildConfig.DOG_API_KEY.isNotBlank()) {
                        header(
                            "x-api-key",
                            BuildConfig.DOG_API_KEY
                        )
                    }
                }
                .build()

            chain.proceed(request)
        }
        .build()

    val api: DogApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                MoshiConverterFactory.create(moshi)
            )
            .build()
            .create(DogApi::class.java)
    }
}