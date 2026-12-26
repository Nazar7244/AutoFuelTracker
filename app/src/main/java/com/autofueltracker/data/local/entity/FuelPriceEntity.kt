package com.autofueltracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cached fuel prices for offline-first support.
 */
@Entity(tableName = "fuel_prices")
data class FuelPriceEntity(
    @PrimaryKey val fuelType: String,
    val priceKzt: Double,
    val stationName: String,
    val updatedAtMillis: Long
)
