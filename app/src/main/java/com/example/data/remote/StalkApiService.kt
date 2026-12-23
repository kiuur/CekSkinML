package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.Proxy
import java.util.concurrent.TimeUnit

interface StalkApiService {
    @GET("api/stalk")
    suspend fun stalkAccount(
        @Query("userId") userId: String,
        @Query("zone") zone: String,
    ): Response<ResponseBody>

    @GET("api/search")
    suspend fun searchPlayers(
        @Query("q") query: String,
        @Query("limit") limit: Int = 50,
    ): Response<ResponseBody>
}

object NetworkModule {
    const val BASE_URL = "https://kyuurzy.sang.ceo/"

    val moshi: Moshi = Moshi.Builder()
        .add(SeriesEntryAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val imageOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(0, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .writeTimeout(0, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                if (!BuildConfig.DEBUG) {
                    proxy(Proxy.NO_PROXY)
                }
            }
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .connectTimeout(0, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .writeTimeout(0, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                if (!BuildConfig.DEBUG) {
                    proxy(Proxy.NO_PROXY)
                }
            }
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("User-Agent", "MLFinder-Android/1.0")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()
    }

    val apiService: StalkApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .build()
            .create(StalkApiService::class.java)
    }
}
