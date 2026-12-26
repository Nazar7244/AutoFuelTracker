package com.autofueltracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a single refueling record in Room.
 */
@Entity(tableName = "refuels")
data class RefuelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val odometerKm: Int,
    val liters: Double,
    val pricePerLiter: Double,
    val fuelType: String,
    val isFullTank: Boolean = true,
    val note: String = ""
) {
    val totalCost: Double
        get() = liters * pricePerLiter
}
