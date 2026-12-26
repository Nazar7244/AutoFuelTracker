package com.autofueltracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Single car profile stored in Room.
 * Tracks current odometer, oil change interval, and last oil change mileage.
 */
@Entity(tableName = "car_profile")
data class CarProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val currentOdometerKm: Int,
    val lastOilChangeKm: Int,
    val oilIntervalKm: Int = 8000,
    val defaultFuelType: String = "АИ-92"
)
