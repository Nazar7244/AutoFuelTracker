package com.autofueltracker.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FuelPriceDto(
    @SerializedName("fuel_type") val fuelType: String?,
    @SerializedName("price_kzt") val priceKzt: Double?,
    @SerializedName("station") val stationName: String?
)

data class FuelPriceResponseDto(
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("prices") val prices: List<FuelPriceDto>?
)
