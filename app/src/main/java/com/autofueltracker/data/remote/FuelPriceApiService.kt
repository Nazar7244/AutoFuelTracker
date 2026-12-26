package com.autofueltracker.data.remote

import com.autofueltracker.data.remote.dto.FuelPriceResponseDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface FuelPriceApiService {

    /**
     * Fetches current fuel prices in KZT.
     * Replace the relative path with your own GitHub Gist raw JSON path if needed.
     */
    @GET("prices.json")
    suspend fun getFuelPrices(): FuelPriceResponseDto

    companion object {
        // Default public raw endpoint (replaceable for custom Gist / MockWebServer in tests)
        const val DEFAULT_BASE_URL = "https://raw.githubusercontent.com/autofuel-demo/kz-fuel-prices/main/"

        fun create(baseUrl: String = DEFAULT_BASE_URL): FuelPriceApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .writeTimeout(8, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(FuelPriceApiService::class.java)
        }
    }
}
